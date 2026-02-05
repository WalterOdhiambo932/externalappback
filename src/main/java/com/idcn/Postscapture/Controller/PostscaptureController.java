package com.idcn.Postscapture.Controller;

import com.idcn.Postscapture.Entity.PostscaptureEntity;
import com.idcn.Postscapture.Service.PostscaptureService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/idcn/externaluse/inside/Postscapture")
// Spring WebFlux is implicitly enabled by the Reactive Web dependency
public class PostscaptureController {

    private final PostscaptureService postService;

    public PostscaptureController(PostscaptureService postService) {
        this.postService = postService;
    }

    /**
     * Handles POST request to create a new post.
     * Returns a Mono<ResponseEntity<PostscaptureEntity>>
     */


//    @PostMapping(value = "/Addposts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    @ResponseStatus(HttpStatus.CREATED)
//    public Mono<PostscaptureEntity> createPost(
//            @RequestPart(value = "file", required = false) Mono<FilePart> filePartMono,
//            @RequestPart("data") PostscaptureEntity postEntity) {
//
//        // We pass both to the service to handle the logic together
//        return postService.savePostWithFile(postEntity, filePartMono);
//    }
//
//    @PostMapping(value = "/Addposts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public Mono<PostscaptureEntity> addPost(
//            @RequestPart("data") PostscaptureEntity postEntity,
//            @RequestPart("file") Flux<FilePart> filePartFlux // Use Flux here!
//    ) {
//        return postService.savePostWithFile(postEntity, filePartFlux);
//    }

    @PostMapping(value = "/Addposts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<PostscaptureEntity> addPost(
            @RequestPart("data") PostscaptureEntity postEntity,
            @RequestPart(value = "file", required = false) Flux<FilePart> filePartFlux // Add required = false
    ) {
        // If filePartFlux is null because it's not required,
        // we pass an empty Flux to the service to trigger switchIfEmpty
        Flux<FilePart> actualFlux = (filePartFlux != null) ? filePartFlux : Flux.empty();

        return postService.savePostWithFile(postEntity, actualFlux);
    }
    /**
     * Handles GET request to fetch a single post by ID.
     * Returns Mono<ResponseEntity<PostscaptureEntity>>
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<PostscaptureEntity>> getPostById(@PathVariable String id) {

        return postService.getPostById(id)
                // .map(post -> ...): When a post is found, we map it to the desired ResponseEntity.
                .map(post -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(post))

                // .defaultIfEmpty(...): If the Mono from the service is empty (not found),
                // this returns the final, non-reactive ResponseEntity<PostscaptureEntity>
                // which WebFlux wraps into the final output Mono.
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }


    /**
     * Handles GET request to fetch all posts.
     * Returns Flux<PostscaptureEntity>
     */
    @GetMapping("/Getposts")
    public Flux<PostscaptureEntity> getAllPosts() {
        // Returning a Flux allows the server to stream results to the client,
        // rather than waiting for the entire list to be generated.
        return postService.getAllPosts();
    }

    /**
     * Handles PUT request to update an existing post.
     * Returns Mono<ResponseEntity<PostscaptureEntity>>
     */
    @PutMapping("/Updateposts/{id}")
    public Mono<ResponseEntity<PostscaptureEntity>> updatePost(
            @PathVariable String id,
            @RequestBody PostscaptureEntity postEntity) {

        return postService.updatePost(id, postEntity)
                .map(updatedPost -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(updatedPost))

                // 1. FIX for onErrorResume: Must return Mono<ResponseEntity<PostscaptureEntity>>
                //    We cast the raw ResponseEntity<Void> to the expected type to satisfy the compiler.
                .onErrorResume(NoSuchElementException.class, e ->
                        Mono.just(ResponseEntity.notFound().<PostscaptureEntity>build()))

                // 2. FIX for defaultIfEmpty: Must return the expected ResponseEntity<PostscaptureEntity>
                //    We apply the same explicit cast.
                .defaultIfEmpty(ResponseEntity.notFound().<PostscaptureEntity>build());
    }

    /**
     * Handles DELETE request.
     * Returns Mono<ResponseEntity<Void>>
     */


    @DeleteMapping("/Deleteposts/{id}")
    public Mono<ResponseEntity<Void>> deletePost(@PathVariable String id) {
        // Mono<Void> is returned when the operation is complete.
        // We chain a .then() to ensure a 204 No Content response after success.
        return postService.deletePost(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()))
                .defaultIfEmpty(ResponseEntity.noContent().build());
    }
}
