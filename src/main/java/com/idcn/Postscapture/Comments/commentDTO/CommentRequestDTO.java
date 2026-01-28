package com.idcn.Postscapture.Comments.commentDTO;

import lombok.Data;
import java.util.UUID;

@Data
public class CommentRequestDTO {
    private UUID communityusercommentId; // The Post ID
    private UUID parentId;            // Could be the Post ID or another Comment ID
    private UUID userId;
    private String commentBody;
    private int  commentStatus;
    private String  likescounter;
}



