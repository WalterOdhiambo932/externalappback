package com.idcn.Postscapture.Likes.LikesController;

import com.idcn.Postscapture.Likes.LikeRequestDTO.LikeRequestDTO;
import com.idcn.Postscapture.Likes.LikeService.LikeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/idcn/externaluse/inside/community/Likes")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }



    @PostMapping("/AddLikes")
    public Mono<String> toggleLike(@RequestBody LikeRequestDTO request) {
        // This allows the "Liked successfully" string or the Error message to reach Postman
        return likeService.toggleLike(request);
    }


    @GetMapping("/count/{itemId}")
    public Mono<ResponseEntity<Long>> getCount(@PathVariable UUID itemId) {
        return likeService.getLikeCount(itemId)
                .map(ResponseEntity::ok);
    }

}

