package com.idcn.Postscapture.Service.Impl;
import com.idcn.Postscapture.Entity.PostscaptureEntity;
import com.idcn.Postscapture.Likes.LikesRepo.LikeRepo;
import com.idcn.Postscapture.Repo.PostscaptureRepo;
import com.idcn.Postscapture.Service.PostscaptureService;
import com.idcn.Postscapture.VideoCompressor.VideoCompressor;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
//import io.minio.messages.Part;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.cassandra.core.query.CassandraPageRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.scheduler.Schedulers;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.Base64;
import java.util.Iterator;
import java.util.UUID;

// Note: No @Transactional annotation is needed here, as Reactive Cassandra is non-blocking.
@Service
public class PostscaptureServiceImpl implements PostscaptureService {

    private final PostscaptureRepo postRepo;
    private final LikeRepo likeRepo;

    private final MinioClient minioClient;

    @Value("${minio.bucket.pics}")
    private String picBucket;

    @Value("${minio.bucket.videos}")
    private String videoBucket;

    @Value("${minio.url}")
    private String minioBaseUrl;




//    public PostscaptureServiceImpl(PostscaptureRepo postRepo) {
//        this.postRepo = postRepo;
//    }

//    public PostscaptureServiceImpl(PostscaptureRepo postRepo, MinioClient minioClient) {
//        this.postRepo = postRepo;
//        this.minioClient = minioClient;
//    }

    public PostscaptureServiceImpl(PostscaptureRepo postRepo, LikeRepo likeRepo, MinioClient minioClient) {
        this.postRepo = postRepo;
        this.likeRepo = likeRepo; // Initialize it here
        this.minioClient = minioClient;
    }

    @Override
    public Mono<PostscaptureEntity> savePostWithFile(PostscaptureEntity postEntity, Flux<FilePart> filePartFlux) {
        return filePartFlux
                .flatMap(this::processAndUpload)
                .collectList()
                .flatMap(mediaList -> {
                    preparePostEntity(postEntity);
                    postEntity.setMediaUrls(mediaList.isEmpty() ? null : mediaList);
                    return postRepo.save(postEntity);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    preparePostEntity(postEntity);
                    return postRepo.save(postEntity);
                }));
    }




    private void preparePostEntity(PostscaptureEntity postEntity) {
        if (postEntity.getPostCaptureid() == null) {
            postEntity.setPostCaptureid(UUID.randomUUID());
        }
        postEntity.setDatePosted(new Timestamp(System.currentTimeMillis()));
    }

    private Mono<PostscaptureEntity.MediaRef> processAndUpload(FilePart filePart) {
        String filename = filePart.filename().toLowerCase();

        if (filename.endsWith(".mp4") || filename.endsWith(".mov")) {
            return processVideo(filePart);
        } else {
            return processImage(filePart);
        }
    }

    private Mono<PostscaptureEntity.MediaRef> processImage(FilePart filePart) {
        return filePart.content()
                .map(dataBuffer -> dataBuffer.asInputStream(true))
                .reduce(SequenceInputStream::new)
                .publishOn(Schedulers.boundedElastic()) // Run blocking ImageIO here
                .map(inputStream -> {
                    try {
                        BufferedImage inputImage = ImageIO.read(inputStream);
                        if (inputImage == null) throw new RuntimeException("Invalid image format");

                        // 1. Scale Image
                        int targetWidth = 512;
                        int targetHeight = (int) (inputImage.getHeight() * ((double) targetWidth / inputImage.getWidth()));

                        BufferedImage rgbImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
                        Graphics2D g = rgbImage.createGraphics();
                        g.setPaint(Color.WHITE);
                        g.fillRect(0, 0, targetWidth, targetHeight);
                        g.drawImage(inputImage, 0, 0, targetWidth, targetHeight, null);
                        g.dispose();

                        // 2. Compress to Byte Array
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        saveCompressedImageToStream(rgbImage, baos);
                        byte[] bytes = baos.toByteArray();

                        // 3. Upload to MinIO (Pic Bucket)
                        String fileName = UUID.randomUUID() + ".jpg";
                        uploadToMinio(picBucket, fileName, new ByteArrayInputStream(bytes), bytes.length, "image/jpeg");

                        return createMediaRef(picBucket, fileName, "IMAGE");
                    } catch (Exception e) {
                        throw new RuntimeException("Image upload failed", e);
                    }
                });
    }

    private Mono<PostscaptureEntity.MediaRef> processVideo(FilePart filePart) {
        Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"));
        String baseName = UUID.randomUUID().toString();
        Path sourcePath = tempDir.resolve(baseName + "_in.mp4");
        Path compressedPath = tempDir.resolve(baseName + "_out.mp4");

        return filePart.transferTo(sourcePath)
                .then(Mono.fromCallable(() -> {
                    // Modified Compressor call for Social Media standards
                    // We use CRF (Constant Rate Factor) 23 for TikTok-like quality
                    VideoCompressor compressor = new VideoCompressor("-2:720", 30, "libx264", "fast");
                    compressor.compressSocialReady(sourcePath, compressedPath);

                    File file = compressedPath.toFile();
                    if (!file.exists() || file.length() == 0) {
                        throw new RuntimeException("Compression failed: Output file is empty");
                    }

                    try (InputStream is = new FileInputStream(file)) {
                        uploadToMinio(videoBucket, file.getName(), is, file.length(), "video/mp4");
                    }

                    // Clean up immediately after upload
                    Files.deleteIfExists(sourcePath);
                    Files.deleteIfExists(compressedPath);

                    return createMediaRef(videoBucket, file.getName(), "VIDEO");
                }).subscribeOn(Schedulers.boundedElastic()));
    }




    private void uploadToMinio(String bucket, String name, InputStream stream, long size, String contentType) throws Exception {
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucket).object(name)
                .stream(stream, size, -1)
                .contentType(contentType).build());
    }

    private PostscaptureEntity.MediaRef createMediaRef(String bucket, String fileName, String type) {
        PostscaptureEntity.MediaRef media = new PostscaptureEntity.MediaRef();
        media.setMediaType(type);
        // The URL is now fully fetchable from the MinIO server
        media.setMediaUrl( bucket + "/" + fileName);
        return media;
    }

    private void saveCompressedImageToStream(BufferedImage image, OutputStream os) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(os)) {
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(0.75f);
            }
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
    }





    @Override
    public Mono<PostscaptureEntity> getPostById(String postId) {
        // findById returns Mono<PostscaptureEntity>
        return postRepo.findById(postId);
    }

//    @Override
//    public Flux<PostscaptureEntity> getAllPosts() {
//        // findAll returns Flux<PostscaptureEntity>
//        return postRepo.findAll();
//    }

//    @Override
//    public Mono<Slice<PostscaptureEntity>> getAllPosts(int page) {
//        // We define the size as 10 here
//        Pageable pageable = PageRequest.of(page, 3);
//
//        return postRepo.findAllBy(pageable);
//    }

//
//    public Mono<Slice<PostscaptureEntity>> getAllPosts(String pagingStateHex) {
//        Pageable pageable;
//
//        if (pagingStateHex == null || pagingStateHex.isEmpty()) {
//            // First page
//            pageable = CassandraPageRequest.of(PageRequest.of(0, 10), null);
//        } else {
//            // Subsequent pages using the hex token
//            ByteBuffer buffer = ByteBuffer.wrap(Base64.getDecoder().decode(pagingStateHex));
//            pageable = CassandraPageRequest.of(PageRequest.of(0, 10), buffer);
//        }
//
//        return postRepo.findAllBy(pageable);
//    }


//    @Override
//    public Mono<Slice<PostscaptureEntity>> getAllPosts(String pagingState) {
//        Pageable pageable;
//
//        // Check if the pagingState is null, empty, or just a "0" string
//        if (pagingState == null || pagingState.isEmpty() || pagingState.equals("0")) {
//            // Request the very first page
//            pageable = CassandraPageRequest.first(3);
//        } else {
//            try {
//                // Attempt to decode the real token
//                ByteBuffer buffer = ByteBuffer.wrap(Base64.getDecoder().decode(pagingState));
//                pageable = CassandraPageRequest.of(PageRequest.of(0, 3), buffer);
//            } catch (IllegalArgumentException e) {
//                // If decoding fails (like if someone sends "1"), default to the first page
//                pageable = CassandraPageRequest.first(3);
//            }
//        }
//
//        return postRepo.findAllBy(pageable);
//    }



    public Mono<Slice<PostscaptureEntity>> getAllPosts(String pagingState, String currentUserId) {
        Pageable pageable;

        if (pagingState == null || pagingState.isEmpty() || pagingState.equals("0")) {
            pageable = CassandraPageRequest.first(3);
        } else {
            try {
                ByteBuffer buffer = ByteBuffer.wrap(Base64.getDecoder().decode(pagingState));
                pageable = CassandraPageRequest.of(PageRequest.of(0, 3), buffer);
            } catch (IllegalArgumentException e) {
                pageable = CassandraPageRequest.first(3);
            }
        }

        return postRepo.findAllBy(pageable)
                .flatMap(slice -> {
                    // Convert the list of posts into a Flux to process them in parallel
                    return Flux.fromIterable(slice.getContent())
                            .flatMap(post -> {
                                // Check if this specific user has liked this post
                                return likeRepo.findByExtneralusersgeneralidAndPostorcommentid(
                                                UUID.fromString(currentUserId),
                                                post.getPostCaptureid()
                                        )
                                        .hasElement()
                                        .map(exists -> {
                                            post.setLikedByUser(exists); // Populate the transient field
                                            return post;
                                        });
                            })
                            .collectList()
                            .map(processedList -> {
                                // Return a new slice containing the updated posts
                                return new SliceImpl<>(processedList, slice.getPageable(), slice.hasNext());
                            });
                });
    }

    @Override
    public Mono<PostscaptureEntity> updatePost(String postId, PostscaptureEntity updatedPost) {
        // 1. Find the existing entity (returns Mono<PostscaptureEntity>)
        return postRepo.findById(postId)
                // 2. If found (map), update the fields
                .flatMap(existingPost -> {
                    // Update fields (excluding the Primary Key)
                    existingPost.setPostTitle(updatedPost.getPostTitle());
                    existingPost.setPostsContent(updatedPost.getPostsContent());
                    existingPost.setPosttags(updatedPost.getPosttags());
                  //  existingPost.setDatePosted(updatedPost.getDatePosted());
                  //  existingPost.setMediaUrls(updatedPost.getMediaUrls());

                    // 3. Save the updated entity and return the resulting Mono<PostscaptureEntity>
                    return postRepo.save(existingPost);
                })
                // Optional: Handle case where post is not found, e.g., throw a custom exception
                .switchIfEmpty(Mono.error(new RuntimeException("Post not found with ID: " + postId)));
    }

    @Override
    public Mono<Void> deletePost(String postId) {
        return postRepo.deleteById(postId);
        // deleteById already returns Mono<Void>, correctly fulfilling the contract.
    }




    public Mono<PostscaptureEntity> repost(UUID originalPostId, String userId, String repostComment) {
        return postRepo.findById(originalPostId.toString())
                .flatMap(originalPost -> {
                    PostscaptureEntity newRepost = new PostscaptureEntity();

                    // 1. Set the new metadata
                    newRepost.setPostCaptureid(UUID.randomUUID());
                    newRepost.setExtneralusersgeneralid(UUID.fromString(userId)); // The person reposting
                    newRepost.setDatePosted(new Timestamp(System.currentTimeMillis()));
                    newRepost.setMediaUrls(originalPost.getMediaUrls()); // Copy from original
                    newRepost.setPoststatus("Active"); // Or originalPost.getPoststatus()

                    // 2. Add the repost logic
                    // If the user added a comment while reposting, use it.
                    // Otherwise, you might want to indicate it's a repost.
                    newRepost.setPostsContent(repostComment != null ? repostComment : "Reposted");

                    // 3. Link the media from the original post (No new upload needed!)
                    newRepost.setMediaUrls(originalPost.getMediaUrls());

                    // 4. (Optional) Set a parent ID field if your entity has one to track threads
                    // newRepost.setParentPostId(originalPostId);

                    return postRepo.save(newRepost);
                });
    }




}