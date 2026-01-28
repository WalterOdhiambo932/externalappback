package com.idcn.Postscapture.Likes.likesEntity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;
@NoArgsConstructor
@Data
@Table("community_likes_by_user")
public class LikeEntity {
    @PrimaryKeyColumn(name = "extneralusersgeneralid", type = PrimaryKeyType.PARTITIONED)
    private UUID extneralusersgeneralid;

    @PrimaryKeyColumn(name = "post_or_comment_id", type = PrimaryKeyType.CLUSTERED)
    private UUID postorcommentid;

    @Column("post_orcomment_type")
    private String postorcommenttype;

    @Column("created_at")
    private Instant createdAt;


    public LikeEntity(UUID extneralusersgeneralid, UUID postorcommentid, String postorcommenttype, Instant createdAt) {
        this.extneralusersgeneralid = extneralusersgeneralid;
        this.postorcommentid = postorcommentid;
        this.postorcommenttype = postorcommenttype;
        this.createdAt = createdAt;
    }
}