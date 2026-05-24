package com.idcn.Postscapture.Likes.LikeService;

import com.idcn.Postscapture.Comments.Repo.CommentRepo;

import com.idcn.Postscapture.Likes.LikeRequestDTO.LikeRequestDTO;
import com.idcn.Postscapture.Likes.LikesRepo.LikeRepo;
import com.idcn.Postscapture.Likes.likesEntity.LikeEntity;
import com.idcn.Postscapture.Repo.PostscaptureRepo;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

@Service
public class LikeServiceImpl implements LikeService {

    private final LikeRepo likeRepo;
    private final PostscaptureRepo postRepo;
    private final CommentRepo commentRepo;

    public LikeServiceImpl(LikeRepo likeRepo, PostscaptureRepo postRepo, CommentRepo commentRepo) {
        this.likeRepo = likeRepo;
        this.postRepo = postRepo;
        this.commentRepo = commentRepo;
    }



    @Override
    public Mono<String> toggleLike(LikeRequestDTO dto) {
        return likeRepo.findByExtneralusersgeneralidAndPostorcommentid(
                        dto.getExtneralusersgeneralid(),
                        dto.getPostorcommentid()
                )
                .hasElement() // This returns Mono<Boolean>: true if like exists, false if not
                .flatMap(exists -> {
                    if (exists) {
                        return unlikeItem(dto);
                    } else {
                        return likeItem(dto);
                    }
                });
    }


    private Mono<String> likeItem(LikeRequestDTO dto) {
        LikeEntity entity = new LikeEntity(dto.getExtneralusersgeneralid(), dto.getPostorcommentid(), dto.getPostorcommenttype(), Instant.now());
        return likeRepo.save(entity)
                .then(updateCount(dto, 1))
                .thenReturn("Liked successfully");
    }

    private Mono<String> unlikeItem(LikeRequestDTO dto) {
        return likeRepo.deleteByUserIdAndItemId(dto.getExtneralusersgeneralid(), dto.getPostorcommentid())
                .then(updateCount(dto, -1))
                .thenReturn("Unliked successfully");
    }



    private Mono<Void> updateCount(LikeRequestDTO dto, int delta) {
        if ("post".equalsIgnoreCase(dto.getPostorcommenttype())) {
            // FIX: Use the UUID directly, do not convert to String
            return postRepo.findById(String.valueOf(dto.getPostorcommentid()))
                    //return postRepo.findById(dto.getPostorcommentid())
                    .flatMap(post -> {
                        String countStr = post.getNumberoflikes();
                        int current = (countStr == null || countStr.trim().isEmpty()) ? 0 : Integer.parseInt(countStr);
                        post.setNumberoflikes(String.valueOf(current + delta));
                        return postRepo.save(post);
                    })
                    .switchIfEmpty(Mono.error(new RuntimeException("Post not found with ID: " + dto.getPostorcommentid())))
                    .then();
        } else {
            return commentRepo.findByCommentIdAndCommunityusercommentId(dto.getPostorcommentid(), dto.getPartitionId())
                    .flatMap(comment -> {
                        String countStr = comment.getLikescounter();
                        int current = (countStr == null || countStr.trim().isEmpty()) ? 0 : Integer.parseInt(countStr);
                        comment.setLikescounter(String.valueOf(current + delta));
                        return commentRepo.save(comment);
                    })
                    .switchIfEmpty(Mono.error(new RuntimeException("Comment not found for given IDs")))
                    .then();
        }
    }


    @Override
    public Mono<Long> getLikeCount(UUID itemId) {
        // .defaultIfEmpty(0L) is CRITICAL here.
        // Without it, an empty result triggers a 404 in WebFlux.
        return likeRepo.countByPostorcommentid(itemId)
                .defaultIfEmpty(0L);
    }

}