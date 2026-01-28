package com.idcn.Postscapture.Comments.commentsController;

import com.idcn.Postscapture.Comments.Service.CommentService;
import com.idcn.Postscapture.Comments.commEntity.commentEntity;

import com.idcn.Postscapture.Comments.commentDTO.CommentRequestDTO;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.UUID;

@RestController
@RequestMapping("/idcn/externaluse/inside/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/addComment")
    public Mono<commentEntity> createComment(@RequestBody CommentRequestDTO dto) {
        return commentService.addComment(dto);
    }

    @GetMapping("/post/{postId}")
    public Flux<commentEntity> getComments(@PathVariable UUID postId) {
        return commentService.getCommentsByPostId(postId);
    }


    @PatchMapping("/{postId}/{commentId}/status")
    public Mono<commentEntity> updateStatus(
            @PathVariable UUID postId,
            @PathVariable UUID commentId,
            @RequestParam String status) {
        return commentService.updateCommentStatus(postId, commentId, status);
    }



}