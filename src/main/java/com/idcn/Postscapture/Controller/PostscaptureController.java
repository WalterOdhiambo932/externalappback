package com.idcn.Postscapture.Controller;

import com.idcn.Postscapture.Entity.PostscaptureEntity;
import com.idcn.Postscapture.Service.PostscaptureService;
import org.springframework.data.cassandra.core.query.CassandraPageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;
import java.sql.Timestamp;
import java.util.*;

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






    @PostMapping(value = "/Addposts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<PostscaptureEntity>> addPost(
            @RequestPart("data") PostscaptureEntity postEntity,
            @RequestPart(value = "file", required = false) Flux<FilePart> filePartFlux
    ) {
        System.out.println("DEBUG: Request received for video upload!"); // ADD THIS
        Flux<FilePart> actualFlux = (filePartFlux != null) ? filePartFlux : Flux.empty();

        return postService.savePostWithFile(postEntity, actualFlux)
                .map(savedPost -> ResponseEntity.status(HttpStatus.CREATED).body(savedPost))
                .doOnError(e -> System.err.println("Error saving post: " + e.getMessage()));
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
    public Mono<Map<String, Object>> getPosts(
            @RequestParam(required = false) String pagingState,
            @RequestHeader("X-User-Id") String currentUserId // Extracting the user ID from headers
    ) {
        // Pass both pagingState and currentUserId to the service
        return postService.getAllPosts(pagingState, currentUserId)
                .map(slice -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("posts", slice.getContent());

                    String nextToken = null;
                    if (slice.hasNext()) {
                        Pageable nextEntry = slice.nextPageable();
                        if (nextEntry instanceof CassandraPageRequest) {
                            ByteBuffer state = ((CassandraPageRequest) nextEntry).getPagingState();
                            if (state != null) {
                                // Safe extraction of the paging state bytes
                                byte[] bytes = new byte[state.remaining()];
                                state.duplicate().get(bytes);
                                nextToken = Base64.getEncoder().encodeToString(bytes);
                            }
                        }
                    }

                    response.put("nextPagingState", nextToken);
                    response.put("hasMore", slice.hasNext());
                    return response;
                });
    }
//    public Mono<Map<String, Object>> getPosts(@RequestParam(required = false) String pagingState) {
//        return postService.getAllPosts(pagingState)
//                .map(slice -> {
//                    Map<String, Object> response = new HashMap<>();
//                    response.put("posts", slice.getContent());
//
//                    String nextToken = null;
//                    if (slice.hasNext()) {
//                        Pageable nextEntry = slice.nextPageable();
//                        if (nextEntry instanceof CassandraPageRequest) {
//                            ByteBuffer state = ((CassandraPageRequest) nextEntry).getPagingState();
//                            if (state != null) {
//                                // FIX: Use a safe extraction method instead of .array()
//                                byte[] bytes = new byte[state.remaining()];
//                                state.duplicate().get(bytes);
//                                nextToken = Base64.getEncoder().encodeToString(bytes);
//                            }
//                        }
//                    }
//
//                    response.put("nextPagingState", nextToken);
//                    response.put("hasMore", slice.hasNext());
//                    return response;
//                });
//    }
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

    @PostMapping("/repost/{originalPostId}")
    public Mono<ResponseEntity<PostscaptureEntity>> repost(
            @PathVariable UUID originalPostId,
            @RequestParam String userId,
            @RequestParam(required = false) String comment
    ) {
        return postService.repost(originalPostId, userId, comment)
                .map(repostedItem -> ResponseEntity.status(HttpStatus.CREATED).body(repostedItem))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

}
