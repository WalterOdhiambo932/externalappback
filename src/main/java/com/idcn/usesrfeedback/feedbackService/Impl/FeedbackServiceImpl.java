package com.idcn.usesrfeedback.feedbackService.Impl;



import com.datastax.oss.driver.api.core.uuid.Uuids;
import com.idcn.usesrfeedback.feedbackDTO.FeedbackRequestDTO;
import com.idcn.usesrfeedback.feedbackEntity.FeedbackEntity;
import com.idcn.usesrfeedback.feedbackRepo.FeedbackRepo;
import com.idcn.usesrfeedback.feedbackService.FeedbackService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepo feedbackRepo;

    public FeedbackServiceImpl(FeedbackRepo feedbackRepo) {
        this.feedbackRepo = feedbackRepo;
    }

    @Override
    public Mono<FeedbackEntity> submitFeedback(FeedbackRequestDTO dto) {
        FeedbackEntity entity = new FeedbackEntity();

        // Primary Key components
        entity.setExtneralusersgeneralid(dto.getExtneralusersgeneralid());
        entity.setFeedbackId(Uuids.timeBased()); // Crucial for TIMEUUID columns

        // Data fields
        entity.setTypeOfFeedback(dto.getTypeOfFeedback());
        entity.setTypeOfArea(dto.getTypeOfArea());
        entity.setFeedbackName(dto.getFeedbackName());
        entity.setFeedbackBody(dto.getFeedbackBody());
        entity.setCountryId(dto.getCountryId());
        entity.setLanguageId(dto.getLanguageId());
        entity.setUrlLink(dto.getUrlLink());

        // Metadata
        entity.setCreatedAt(Instant.now());
        entity.setStatus("PENDING");
        entity.setCreatedBy(dto.getExtneralusersgeneralid());

        return feedbackRepo.save(entity);
    }

//    @Override
//    public Mono<FeedbackEntity> updateFeedbackStatus(UUID userId, UUID feedbackId, String newStatus, UUID updatedBy) {
//        // In Cassandra, we query by the full Primary Key for efficiency
//        return feedbackRepo.findByExtneralusersgeneralidAndFeedbackId(userId, feedbackId)
//                .log()
//                .flatMap(existingFeedback -> {
//                    existingFeedback.setStatus(newStatus);
//                    existingFeedback.setUpdatedBy(updatedBy);
//                    existingFeedback.setUpdatedOn(Instant.now());
//                    return feedbackRepo.save(existingFeedback);
//                })
//                .switchIfEmpty(Mono.error(new RuntimeException("Feedback not found for User: " + userId + " and ID: " + feedbackId)));
//    }


    @Override
    public Mono<FeedbackEntity> updateFeedbackStatus(UUID userId, UUID feedbackId, String newStatus, UUID updatedBy) {
        return feedbackRepo.findByExtneralusersgeneralidAndFeedbackId(userId, feedbackId)
                .log("DEBUG_FEEDBACK_FIND") // Labeling the log helps
                .timeout(Duration.ofSeconds(5)) // <--- ADD THIS
                .flatMap(existingFeedback -> {
                    existingFeedback.setStatus(newStatus);
                    existingFeedback.setUpdatedBy(updatedBy);
                    existingFeedback.setUpdatedOn(Instant.now());
                    return feedbackRepo.save(existingFeedback)
                            .log("DEBUG_FEEDBACK_SAVE");
                })
                .switchIfEmpty(Mono.error(new RuntimeException("Feedback not found")))
                .onErrorResume(java.util.concurrent.TimeoutException.class,
                        e -> Mono.error(new RuntimeException("Database took too long to respond")));
    }

    @Override
    public Flux<FeedbackEntity> getUserFeedback(UUID userId) {
        return feedbackRepo.findByExtneralusersgeneralid(userId);
    }
}
