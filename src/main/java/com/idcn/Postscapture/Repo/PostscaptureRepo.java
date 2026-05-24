package com.idcn.Postscapture.Repo;

import com.idcn.Postscapture.Entity.PostscaptureEntity;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import org.springframework.data.domain.Slice;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.data.domain.Pageable;


public interface PostscaptureRepo extends ReactiveCassandraRepository<PostscaptureEntity, String> {

    // Example of a custom reactive query method:
    // Finds all posts with a specific title, returning a stream (Flux)
    Mono<Slice<PostscaptureEntity>> findAllBy(Pageable pageable);


}