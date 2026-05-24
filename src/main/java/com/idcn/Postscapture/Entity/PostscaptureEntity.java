package com.idcn.Postscapture.Entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.*;


import org.springframework.data.annotation.Transient;
import java.sql.Timestamp;
import java.util.List;
import java.util.Set;
import java.util.UUID;


@Data // Provided by Lombok (generates getters, setters, toString, etc.)
@Table("communitypostcapture")
public class PostscaptureEntity {


    @PrimaryKey
    @Column("postcapture_id") // Use snake_case
   // private String postCaptureid;
    private UUID postCaptureid = UUID.randomUUID();

    @Column("post_title")
    private String postTitle;

    @Column("posts_content")
    private String postsContent;

    private Set<String> posttags;

    @Transient
    // This field isn't stored in the 'posts' table, but calculated on the fly
    private boolean likedByUser;

    // Standard getter and setter
    public boolean isLikedByUser() { return likedByUser; }
    public void setLikedByUser(boolean likedByUser) { this.likedByUser = likedByUser; }

    //private Timestamp datePosted;

    @Column("dateposted")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private Timestamp datePosted;

    private String poststatus;

    private UUID extneralusersgeneralid;
    private String Sharedcount;

    private String numberoflikes;






    @CassandraType(type = CassandraType.Name.LIST, typeArguments = CassandraType.Name.UDT, userTypeName = "media_ref")
    private List<MediaRef> mediaUrls;

    @Data
    @NoArgsConstructor  // Generates the correct default constructor
    @AllArgsConstructor // Generates a constructor for all fields
    @UserDefinedType("media_ref")
    public static class MediaRef {

        @Column("mediattype")
        private String mediaType;

        @Column("mediaurl")
        private String mediaUrl;
    }





    }





