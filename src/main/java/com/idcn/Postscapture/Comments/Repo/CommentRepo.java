package com.idcn.Postscapture.Comments.Repo;
import com.idcn.Postscapture.Comments.commEntity.commentEntity;
import org.springframework.data.cassandra.core.mapping.CassandraType;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.cassandra.repository.ReactiveCassandraRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;


@Repository
public interface CommentRepo extends ReactiveCassandraRepository<commentEntity, UUID> {


    // Finds all comments for a specific post partition
    Flux<commentEntity> findByCommunityusercommentId(UUID communityusercommentId);


    Mono<commentEntity> findByCommunityusercommentIdAndCommentId(
            UUID communityusercommentId,
            @CassandraType(type = CassandraType.Name.TIMEUUID) UUID commentId
    );

    @Query("SELECT * FROM communitycomments WHERE comment_id = ?0 AND communityusercomment_id = ?1")
    Mono<commentEntity> findByCommentIdAndCommunityusercommentId(
            @CassandraType(type = CassandraType.Name.TIMEUUID) UUID commentId,
            UUID communityusercommentId
    );





}




