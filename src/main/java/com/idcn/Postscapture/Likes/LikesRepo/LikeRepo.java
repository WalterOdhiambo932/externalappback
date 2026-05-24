package com.idcn.Postscapture.Likes.LikesRepo;



import com.idcn.Postscapture.Likes.likesEntity.LikeEntity;
import org.springframework.data.cassandra.repository.AllowFiltering;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Repository
public interface LikeRepo extends ReactiveCassandraRepository<LikeEntity, UUID> {

        @AllowFiltering
        @Query("SELECT * FROM community_likes_by_user WHERE extneralusersgeneralid = ?0 AND post_or_comment_id = ?1")
        Mono<LikeEntity> findByExtneralusersgeneralidAndPostorcommentid(UUID userId, UUID itemId);


        @AllowFiltering
        @Query("DELETE FROM community_likes_by_user WHERE extneralusersgeneralid = ?0 AND post_or_comment_id = ?1")
        Mono<Void> deleteByUserIdAndItemId(UUID userId, UUID itemId);

        @AllowFiltering
        Mono<Long> countByPostorcommentid(UUID postorcommentid);

}