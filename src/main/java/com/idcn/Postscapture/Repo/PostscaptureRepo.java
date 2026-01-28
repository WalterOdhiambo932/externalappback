package com.idcn.Postscapture.Repo;

import com.idcn.Postscapture.Entity.PostscaptureEntity;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import reactor.core.publisher.Flux;

public interface PostscaptureRepo extends ReactiveCassandraRepository<PostscaptureEntity, String> {

    // Example of a custom reactive query method:
    // Finds all posts with a specific title, returning a stream (Flux)
    Flux<PostscaptureEntity> findByPostTitle(String postTitle);

    // The ReactiveCassandraRepository already provides:
    // Mono<PostscaptureEntity> findById(String id);
    // Mono<PostscaptureEntity> save(PostscaptureEntity entity);
    // Mono<Void> deleteById(String id);
    // Flux<PostscaptureEntity> findAll();
}