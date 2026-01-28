package com.idcn.Postscapture.Comments.Service;

import com.idcn.Postscapture.Comments.Repo.CommentRepo;
import com.idcn.Postscapture.Comments.commEntity.commentEntity;

import com.idcn.Postscapture.Comments.commentDTO.CommentRequestDTO;
import com.datastax.oss.driver.api.core.uuid.Uuids;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepo commentRepo;

    public CommentServiceImpl(CommentRepo commentRepo) {
        this.commentRepo = commentRepo;
    }

    @Override

    public Mono<commentEntity> addComment(CommentRequestDTO dto) {
        commentEntity entity = new commentEntity();

        // 1. Convert the String from DTO to UUID for the Partition Key
        // Ensure the ID passed here is a valid UUID string
        entity.setCommunityusercommentId(UUID.fromString(String.valueOf(dto.getCommunityusercommentId())));

        // 2. Convert User and Parent IDs to UUID objects
        entity.setUserId(UUID.fromString(String.valueOf(dto.getUserId())));
        entity.setParentId(UUID.fromString(String.valueOf(dto.getParentId())));

        // 3. Set the text and status fields
        entity.setComment_body(dto.getCommentBody());
        entity.setCommentStatus(dto.getCommentStatus());

        // Initialize the likes counter if it's a new comment
        entity.setLikescounter("0");

        // 4. Generate the mandatory TIMEUUID (Version 1)
        // This solves the 'TIMEUUID <-> java.util.UUID' codec issue
        entity.setCommentId(com.datastax.oss.driver.api.core.uuid.Uuids.timeBased());

        return commentRepo.save(entity);
    }

    @Override
    public Flux<commentEntity> getCommentsByPostId(UUID postId) {
        return commentRepo.findByCommunityusercommentId(postId);
    }





    @Override
    public Mono<Void> deleteComment(UUID postId, UUID commentId) {
        // Since you have a composite key, you must provide both to delete a specific row
        return commentRepo.findByCommunityusercommentIdAndCommentId(postId, commentId)
                .flatMap(comment -> commentRepo.delete(comment));
    }

    @Override
    public Mono<commentEntity> updateCommentStatus(UUID postId, UUID commentId, String newStatus) {
        return commentRepo.findByCommunityusercommentIdAndCommentId(postId, commentId)
                .flatMap(existingComment -> {
                    // Ensure this matches your Entity type (int vs String)
                    existingComment.setCommentStatus(Integer.parseInt(newStatus));
                    return commentRepo.save(existingComment);
                })
                .switchIfEmpty(Mono.error(new RuntimeException("Comment not found")));
    }

}