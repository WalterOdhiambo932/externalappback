package com.idcn.Postscapture.Likes.LikeRequestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
@Data
@NoArgsConstructor  // <--- MANDATORY for fixing 400 error
@AllArgsConstructor
public class LikeRequestDTO {
    private UUID extneralusersgeneralid;
    private UUID postorcommentid;      // post_id or comment_id
    private String postorcommenttype;      // "post" or "comment"
    private UUID partitionId; // Needed specifically for comment lookups

    // Getters and Setters


}