package com.idcn.Postscapture.Comments.Service;

import com.idcn.Postscapture.Comments.commEntity.commentEntity;
import com.idcn.Postscapture.Comments.commentDTO.CommentRequestDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.UUID;

public interface CommentService {
    Mono<commentEntity> addComment(CommentRequestDTO dto);
    Flux<commentEntity> getCommentsByPostId(UUID postId);

    Mono<commentEntity> updateCommentStatus(UUID postId, UUID commentId, String newStatus);

    Mono<Void> deleteComment(UUID postId, UUID commentId);
}