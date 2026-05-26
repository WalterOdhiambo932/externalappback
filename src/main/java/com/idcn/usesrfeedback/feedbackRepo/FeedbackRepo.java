package com.idcn.usesrfeedback.feedbackRepo;

import com.idcn.usesrfeedback.feedbackEntity.FeedbackEntity;
import org.springframework.data.cassandra.core.mapping.CassandraType;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

//@Repository
//public interface FeedbackRepo extends ReactiveCassandraRepository<FeedbackEntity, UUID> {
//
//    // Use the full Primary Key for high-performance lookup
//    @Query("SELECT * FROM feedback_by_user WHERE extneralusersgeneralid = ?0 AND feedback_id = ?1")
//    Mono<FeedbackEntity> findByExtneralusersgeneralidAndFeedbackId(
//            UUID userId,
//            @CassandraType(type = CassandraType.Name.TIMEUUID) UUID feedbackId
//    );
//
//    Flux<FeedbackEntity> findByExtneralusersgeneralid(UUID userId);
//}


@Repository
public interface FeedbackRepo extends ReactiveCassandraRepository<FeedbackEntity, UUID> {

    // Using Named Parameters to be more explicit with the driver
    @Query("SELECT * FROM feedback_by_user WHERE extneralusersgeneralid = :uId AND feedback_id = :fId")
    Mono<FeedbackEntity> findByExtneralusersgeneralidAndFeedbackId(
            @Param("uId") UUID userId,
            @Param("fId") @CassandraType(type = CassandraType.Name.TIMEUUID) UUID feedbackId
    );

    Flux<FeedbackEntity> findByExtneralusersgeneralid(UUID userId);
}
