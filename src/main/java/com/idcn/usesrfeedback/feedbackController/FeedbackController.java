package com.idcn.usesrfeedback.feedbackController;




import com.idcn.usesrfeedback.feedbackDTO.FeedbackRequestDTO;
import com.idcn.usesrfeedback.feedbackEntity.FeedbackEntity;
import com.idcn.usesrfeedback.feedbackService.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/idcn/externaluse/inside/allareas/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping("/submitfeedback")
    public Mono<FeedbackEntity> createFeedback(@RequestBody FeedbackRequestDTO request) {
        return feedbackService.submitFeedback(request);
    }
//    @PatchMapping("/updatefeedback-status")
//    public Mono<FeedbackEntity> updateStatus(
//            @RequestParam UUID userId,
//            @RequestParam UUID feedbackId,
//            @RequestParam String status,
//            @RequestParam UUID adminId) {
//        return feedbackService.updateFeedbackStatus(userId, feedbackId, status, adminId);
//    }
//
//@PatchMapping("/updatefeedback-status")
//public Mono<ResponseEntity<FeedbackEntity>> updateStatus(
//        @RequestParam UUID userId,
//        @RequestParam UUID feedbackId,
//        @RequestParam String status,
//        @RequestParam UUID adminId) {
//
//    return feedbackService.updateFeedbackStatus(userId, feedbackId, status, adminId)
//            // 1. Set a 10-second timeout so the request doesn't rotate forever
//            .timeout(Duration.ofSeconds(10))
//            // 2. Map the result to a 200 OK Response
//            .map(updatedFeedback -> ResponseEntity.ok(updatedFeedback))
//            // 3. If the service returned an error (like "Feedback not found")
//            .onErrorResume(e -> {
//                System.err.println("Update failed: " + e.getMessage());
//                return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
//            });
//}


    @PatchMapping("/updatefeedback-status")
    public Mono<ResponseEntity<FeedbackEntity>> updateStatus(
            @RequestParam("userId") UUID userId,
            @RequestParam("feedbackId") UUID feedbackId,
            @RequestParam("status") String status,
            @RequestParam("adminId") UUID adminId) {

        // THIS IS THE MOST IMPORTANT LINE FOR DEBUGGING
        System.out.println(">>> REQUEST RECEIVED: User=" + userId + ", Feedback=" + feedbackId);

        return feedbackService.updateFeedbackStatus(userId, feedbackId, status, adminId)
                .timeout(Duration.ofSeconds(10))
                .map(ResponseEntity::ok)
                .onErrorResume(e -> {
                    System.err.println("Update failed: " + e.getMessage());
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }

    @GetMapping("/{userId}")
    public Flux<FeedbackEntity> getFeedbackByUser(@PathVariable UUID userId) {
        return feedbackService.getUserFeedback(userId);
    }
}