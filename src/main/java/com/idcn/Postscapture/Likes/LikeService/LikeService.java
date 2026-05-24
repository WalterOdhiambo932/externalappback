package com.idcn.Postscapture.Likes.LikeService;
import com.idcn.Postscapture.Likes.LikeRequestDTO.LikeRequestDTO;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Service interface for managing likes on posts and comments.
 * Handles the orchestration of relationship tracking and count updates.
 */
public interface LikeService {

    /**
     * Toggles a like for a specific user on a post or comment.
     * If the like exists, it performs an 'unlike' and decrements the count.
     * If it doesn't exist, it performs a 'like' and increments the count.
     * * @param dto The request object containing userId, itemId, type, and partitionId.
     * @return A Mono emitting a success message ("Liked successfully" or "Unliked successfully").
     */
    Mono<String> toggleLike(LikeRequestDTO dto);

    Mono<Long> getLikeCount(UUID itemId);
}