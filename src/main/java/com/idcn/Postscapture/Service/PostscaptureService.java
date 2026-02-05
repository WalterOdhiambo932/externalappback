package com.idcn.Postscapture.Service;



import com.idcn.Postscapture.Entity.PostscaptureEntity;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PostscaptureService {

    // Returns a Mono<PostscaptureEntity> when the save operation is complete
    //Mono<PostscaptureEntity> savePost(PostscaptureEntity postEntity);

    public Mono<PostscaptureEntity> savePostWithFile(PostscaptureEntity postEntity, Flux<FilePart> filePartFlux);

   // Mono<PostscaptureEntity> savePostWithFile(PostscaptureEntity postEntity, Mono<FilePart> filePartMono);

    // Returns a Mono<PostscaptureEntity> if the post is found, Mono.empty() otherwise
    Mono<PostscaptureEntity> getPostById(String postId);

    // Returns a Flux<PostscaptureEntity> for a stream of all posts
    Flux<PostscaptureEntity> getAllPosts();

    // Returns a Mono<PostscaptureEntity> for the updated post
    Mono<PostscaptureEntity> updatePost(String postId, PostscaptureEntity updatedPost);

    // Returns Mono<Void> when the delete operation is complete
    Mono<Void> deletePost(String postId);



}