package com.idcn.Postscapture.Comments.commEntity;

import lombok.Data;
import org.springframework.data.cassandra.core.cql.Ordering;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.*;

import java.util.UUID;

@Data
@Table("communitycomments")
public class commentEntity {

    @PrimaryKeyColumn(
            name = "communityusercomment_id", // Exact match with DB (with underscore)
            ordinal = 0,
            type = PrimaryKeyType.PARTITIONED
    )
    private UUID communityusercommentId;

    @PrimaryKeyColumn(
            name = "comment_id", // Exact match with DB
            ordinal = 1,
            type = PrimaryKeyType.CLUSTERED,
            ordering = Ordering.DESCENDING
    )
    @CassandraType(type = CassandraType.Name.TIMEUUID)
    private UUID commentId;
    @PrimaryKeyColumn(name = "comment_id", ordinal = 1, type = PrimaryKeyType.CLUSTERED)

    @Column("parent_id") // Exact match with DB
    private UUID parentId;

    @Column("user_id") // Exact match with DB
    private UUID userId;

    @Column("comment_body") // Exact match with DB
    private String comment_body;

    @Column("commentstatus") // DB is lowercase 'commentstatus'
    private int commentStatus;

    @Column("likescounter") // DB is lowercase 'likescounter'
    private String likescounter;
}












//@Data
//@Table("communitycomments")
//public class commentEntity {
//
//    @PrimaryKeyColumn(
//            name = "communityusercommentid", // <--- CHANGE TO ALL LOWERCASE
//            ordinal = 0,
//            type = PrimaryKeyType.PARTITIONED
//    )
//    private UUID communityusercommentId;
//
//    @PrimaryKeyColumn(
//            name = "comment_id",
//            ordinal = 1,
//            type = PrimaryKeyType.CLUSTERED,
//            ordering = Ordering.DESCENDING
//    )
//    @CassandraType(type = CassandraType.Name.TIMEUUID)
//    private UUID commentId;
//
//    @Column("parent_id")
//    private UUID parentId; // CHANGED: String -> UUID
//
//    @Column("user_id")
//    private UUID userId;   // CHANGED: String -> UUID
//
//    @Column("comment_body")
//    private String comment_body;
//
//    @Column("commentstatus") // Changed to match your SQL "commentStatus"
//    private int commentStatus;
//
//    @Column("likescounter")
//    private String likescounter;
//}











//@Data // Provided by Lombok (generates getters, setters, toString, etc.)
//@Table("communitycomments")
//public class commentEntity {
//
//
//        @PrimaryKeyColumn(
//                name = "communityusercomment_id", // Changed to snake_case
//                ordinal = 0,
//                type = PrimaryKeyType.PARTITIONED
//        )
//        private UUID communityusercommentId;
//
//        @PrimaryKeyColumn(
//                name = "comment_id",
//                ordinal = 1,
//                type = PrimaryKeyType.CLUSTERED,
//                ordering = Ordering.DESCENDING
//        )
//        @CassandraType(type = CassandraType.Name.TIMEUUID)
//
//        private UUID commentId;
//
//
//
//    @Column("parent_id")
//    private String parentId;
//
//    @Column("user_id")
//    private String userId;
//
//    private String comment_body;
//
//
//    private int commentStatus;
//
//
//    @Column("likescounter")
//    private String likescounter; // Ensure it is exactly this name (no capital C)
//
//    // If NOT using Lombok, the getter must be exactly:
//    public String getLikescounter() {
//        return likescounter;
//    }
//
//    public void setLikescounter(String likescounter) {
//        this.likescounter = likescounter;
//    }
//
//}



