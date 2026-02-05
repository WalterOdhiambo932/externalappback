package com.idcn.Postscapture.Service.Impl;
import com.idcn.Postscapture.Entity.PostscaptureEntity;
import com.idcn.Postscapture.Repo.PostscaptureRepo;
import com.idcn.Postscapture.Service.PostscaptureService;
import com.idcn.Postscapture.VideoCompressor.VideoCompressor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.http.codec.multipart.FilePart;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

// Note: No @Transactional annotation is needed here, as Reactive Cassandra is non-blocking.
@Service
public class PostscaptureServiceImpl implements PostscaptureService {

    private final PostscaptureRepo postRepo;

    public PostscaptureServiceImpl(PostscaptureRepo postRepo) {
        this.postRepo = postRepo;
    }
//
//@Override
//    public Mono<PostscaptureEntity> savePostWithFile(PostscaptureEntity postEntity, Mono<FilePart> filePartMono) {
//        String uploadDir = "/Users/woodhiambo/Documents/postvideoandimages";
//        java.io.File directory = new java.io.File(uploadDir);
//        if (!directory.exists()) {
//            directory.mkdirs();
//        }
//
//        // Initialize the compressor with your desired settings
//        VideoCompressor compressor = new VideoCompressor("1280x720", 30, "H.264", "medium");
//
//        return filePartMono.flatMap(filePart -> {
//            String originalFilename = filePart.filename();
//            String extension = originalFilename.contains(".") ?
//                    originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
//
//
//
//            String uniqueName = postEntity.getExtneralusersgeneralid() + "_"
//                    + System.currentTimeMillis() + "_"
//                    + UUID.randomUUID().toString().substring(0, 8)
//                    + extension;
//
//            Path targetPath = Paths.get(uploadDir).resolve(uniqueName);
//            Path compressedPath = Paths.get(uploadDir).resolve("compressed_" + uniqueName);
//
//            return filePart.transferTo(targetPath)
//                    .then(Mono.fromRunnable(() -> {
//                        // Only compress if it's a video
//                        if (extension.equalsIgnoreCase(".mp4") || extension.equalsIgnoreCase(".mov")) {
//                            compressor.compress(targetPath, compressedPath);
//                        }
//                    }))
//                    .then(Mono.defer(() -> {
//                        PostscaptureEntity.MediaRef media = new PostscaptureEntity.MediaRef();
//
//                        // Update URL to point to the compressed version if it exists
//                        String finalFileName = (extension.equalsIgnoreCase(".mp4")) ? "compressed_" + uniqueName : uniqueName;
//                        media.setMediaUrl("/media/content/" + finalFileName);
//
//                        String type = (extension.equalsIgnoreCase(".mp4") || extension.equalsIgnoreCase(".mov")) ? "VIDEO" : "IMAGE";
//                        media.setMediaType(type);
//                        postEntity.setDatePosted(new Timestamp(System.currentTimeMillis()));
//                        postEntity.setMediaUrls(List.of(media));
//                        return postRepo.save(postEntity);
//                    }));
//        });
//    }
//
//    @Override
//    public Mono<PostscaptureEntity> savePostWithFile(PostscaptureEntity postEntity, Mono<FilePart> filePartMono) {
//        String uploadDir = "/Users/woodhiambo/Documents/postvideoandimages";
//        java.io.File directory = new java.io.File(uploadDir);
//        if (!directory.exists()) {
//            directory.mkdirs();
//        }
//
//        VideoCompressor compressor = new VideoCompressor("1280x720", 30, "H.264", "medium");
//
//        // We use flatMap for the file logic, but we MUST provide a fallback for when the Mono is empty
//        return filePartMono
//                .flatMap(filePart -> {
//                    // --- CASE 1: FILE IS PRESENT ---
//                    String originalFilename = filePart.filename();
//                    String extension = originalFilename.contains(".") ?
//                            originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
//
//                    String uniqueName = postEntity.getExtneralusersgeneralid() + "_"
//                            + System.currentTimeMillis() + "_"
//                            + UUID.randomUUID().toString().substring(0, 8)
//                            + extension;
//
//                    Path targetPath = Paths.get(uploadDir).resolve(uniqueName);
//                    Path compressedPath = Paths.get(uploadDir).resolve("compressed_" + uniqueName);
//
//                    return filePart.transferTo(targetPath)
//                            .then(Mono.fromRunnable(() -> {
//                                if (extension.equalsIgnoreCase(".mp4") || extension.equalsIgnoreCase(".mov")) {
//                                    compressor.compress(targetPath, compressedPath);
//                                }
//                            }))
//                            .then(Mono.defer(() -> {
//                                PostscaptureEntity.MediaRef media = new PostscaptureEntity.MediaRef();
//                                String finalFileName = (extension.equalsIgnoreCase(".mp4")) ? "compressed_" + uniqueName : uniqueName;
//
//                                media.setMediaUrl("/media/content/" + finalFileName);
//                                String type = (extension.equalsIgnoreCase(".mp4") || extension.equalsIgnoreCase(".mov")) ? "VIDEO" : "IMAGE";
//                                media.setMediaType(type);
//
//                                postEntity.setDatePosted(new Timestamp(System.currentTimeMillis()));
//                                postEntity.setMediaUrls(List.of(media));
//
//                                return postRepo.save(postEntity);
//                            }));
//                })
//                .switchIfEmpty(Mono.defer(() -> {
//                    // --- CASE 2: NO FILE PROVIDED ---
//                    // Ensure basic fields are set before saving text-only post
//                    if (postEntity.getPostCaptureid() == null) {
//                        postEntity.setPostCaptureid(UUID.randomUUID());
//                    }
//                    postEntity.setDatePosted(new Timestamp(System.currentTimeMillis()));
//                    postEntity.setMediaUrls(null); // Explicitly no media
//
//                    return postRepo.save(postEntity);
//                }))
//                .doOnSuccess(savedPost -> System.out.println("Successfully saved post: " + savedPost.getPostCaptureid()))
//                .doOnError(error -> System.err.println("Failed to save post: " + error.getMessage()));
//    }
//

//
//    @Override
//    public Mono<PostscaptureEntity> savePostWithFile(PostscaptureEntity postEntity, Flux<FilePart> filePartFlux) {
//        String uploadDir = "/Users/woodhiambo/Documents/postvideoandimages";
//        java.io.File directory = new java.io.File(uploadDir);
//        if (!directory.exists()) directory.mkdirs();
//
//        VideoCompressor compressor = new VideoCompressor("1280x720", 30, "H.264", "medium");
//
//        // 1. Process all files in the Flux
//        return filePartFlux
//                .flatMap(filePart -> {
//                    String originalFilename = filePart.filename();
//                    String extension = originalFilename.contains(".") ?
//                            originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
//
//                    String uniqueName = postEntity.getExtneralusersgeneralid() + "_"
//                            + System.currentTimeMillis() + "_"
//                            + UUID.randomUUID().toString().substring(0, 8) + extension;
//
//                    Path targetPath = Paths.get(uploadDir).resolve(uniqueName);
//                    Path compressedPath = Paths.get(uploadDir).resolve("compressed_" + uniqueName);
//
//                    // Transfer file and return the MediaRef object
//                    return filePart.transferTo(targetPath)
//                            .then(Mono.fromRunnable(() -> {
//                                if (extension.equalsIgnoreCase(".mp4") || extension.equalsIgnoreCase(".mov")) {
//                                    compressor.compress(targetPath, compressedPath);
//                                }
//                            }))
//                            .then(Mono.fromCallable(() -> {
//                                PostscaptureEntity.MediaRef media = new PostscaptureEntity.MediaRef();
//                                String finalFileName = (extension.equalsIgnoreCase(".mp4")) ? "compressed_" + uniqueName : uniqueName;
//                                media.setMediaUrl("/media/content/" + finalFileName);
//                                media.setMediaType((extension.equalsIgnoreCase(".mp4") || extension.equalsIgnoreCase(".mov")) ? "VIDEO" : "IMAGE");
//                                return media;
//                            }));
//                })
//                // 2. Collect all MediaRef objects into a List
//                .collectList()
//                .flatMap(mediaList -> {
//                    postEntity.setDatePosted(new Timestamp(System.currentTimeMillis()));
//                    postEntity.setMediaUrls(mediaList.isEmpty() ? null : mediaList);
//
//                    if (postEntity.getPostCaptureid() == null) {
//                        postEntity.setPostCaptureid(UUID.randomUUID());
//                    }
//                    return postRepo.save(postEntity);
//                })
//                // 3. Handle the case where the Flux was empty (No files sent)
//                .switchIfEmpty(Mono.defer(() -> {
//                    postEntity.setDatePosted(new Timestamp(System.currentTimeMillis()));
//                    postEntity.setMediaUrls(null);
//                    if (postEntity.getPostCaptureid() == null) {
//                        postEntity.setPostCaptureid(UUID.randomUUID());
//                    }
//                    return postRepo.save(postEntity);
//                }));
//    }
//
@Override
public Mono<PostscaptureEntity> savePostWithFile(PostscaptureEntity postEntity, Flux<FilePart> filePartFlux) {
    String uploadDir = "/Users/woodhiambo/Documents/postvideoandimages";
    java.io.File directory = new java.io.File(uploadDir);
    if (!directory.exists()) {
        directory.mkdirs();
    }

    VideoCompressor compressor = new VideoCompressor("1280x720", 30, "H.264", "medium");

    return filePartFlux
            .flatMap(filePart -> {
                // --- CASE 1: PROCESSING EACH FILE IN THE FLUX ---
                String originalFilename = filePart.filename();
                String extension = originalFilename.contains(".") ?
                        originalFilename.substring(originalFilename.lastIndexOf(".")) : "";

                String uniqueName = postEntity.getExtneralusersgeneralid() + "_"
                        + System.currentTimeMillis() + "_"
                        + UUID.randomUUID().toString().substring(0, 8)
                        + extension;

                Path targetPath = Paths.get(uploadDir).resolve(uniqueName);
                Path compressedPath = Paths.get(uploadDir).resolve("compressed_" + uniqueName);

                return filePart.transferTo(targetPath)
                        .then(Mono.fromRunnable(() -> {
                            if (extension.equalsIgnoreCase(".mp4") || extension.equalsIgnoreCase(".mov")) {
                                compressor.compress(targetPath, compressedPath);
                            }
                        }))
                        .then(Mono.fromCallable(() -> {
                            PostscaptureEntity.MediaRef media = new PostscaptureEntity.MediaRef();
                            String finalFileName = (extension.equalsIgnoreCase(".mp4") || extension.equalsIgnoreCase(".mov"))
                                    ? "compressed_" + uniqueName : uniqueName;

                            media.setMediaUrl("/media/content/" + finalFileName);
                            String type = (extension.equalsIgnoreCase(".mp4") || extension.equalsIgnoreCase(".mov")) ? "VIDEO" : "IMAGE";
                            media.setMediaType(type);
                            return media;
                        }));
            })
            .collectList() // This gathers all MediaRef objects into a List
            .flatMap(mediaList -> {
                // If files were sent, the list won't be empty here
                if (postEntity.getPostCaptureid() == null) {
                    postEntity.setPostCaptureid(UUID.randomUUID());
                }
                postEntity.setDatePosted(new Timestamp(System.currentTimeMillis()));
                postEntity.setMediaUrls(mediaList); // Add the list of images/videos
                return postRepo.save(postEntity);
            })
            .switchIfEmpty(Mono.defer(() -> {
                // --- CASE 2: NO FILE PROVIDED (Stream was empty) ---
                if (postEntity.getPostCaptureid() == null) {
                    postEntity.setPostCaptureid(UUID.randomUUID());
                }
                postEntity.setDatePosted(new Timestamp(System.currentTimeMillis()));
                postEntity.setMediaUrls(null); // Explicitly no media
                return postRepo.save(postEntity);
            }))
            .doOnSuccess(savedPost -> System.out.println("Successfully saved post: " + savedPost.getPostCaptureid()))
            .doOnError(error -> System.err.println("Failed to save post: " + error.getMessage()));
}

    @Override
    public Mono<PostscaptureEntity> getPostById(String postId) {
        // findById returns Mono<PostscaptureEntity>
        return postRepo.findById(postId);
    }

    @Override
    public Flux<PostscaptureEntity> getAllPosts() {
        // findAll returns Flux<PostscaptureEntity>
        return postRepo.findAll();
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


}