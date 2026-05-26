package com.idcn.usesrfeedback.feedbackService;




import com.idcn.usesrfeedback.feedbackDTO.FeedbackRequestDTO;
import com.idcn.usesrfeedback.feedbackEntity.FeedbackEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.UUID;

public interface FeedbackService {
    Mono<FeedbackEntity> submitFeedback(FeedbackRequestDTO dto);
    Flux<FeedbackEntity> getUserFeedback(UUID userId);

    // New method for updating status
    Mono<FeedbackEntity> updateFeedbackStatus(UUID userId, UUID feedbackId, String newStatus, UUID updatedBy);
}