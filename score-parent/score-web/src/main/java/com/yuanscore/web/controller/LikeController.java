package com.yuanscore.web.controller;

import com.yuanscore.service.service.LikeService;
import com.yuanscore.web.util.Result;
import com.yuanscore.web.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "点赞")
@RestController
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @Operation(summary = "点赞")
    @PostMapping("/api/v1/scores/{id}/like")
    public Result<Void> like(@PathVariable Long id) {
        likeService.like(UserContext.getUserId(), id);
        return Result.ok();
    }

    @Operation(summary = "取消点赞")
    @DeleteMapping("/api/v1/scores/{id}/like")
    public Result<Void> unlike(@PathVariable Long id) {
        likeService.unlike(UserContext.getUserId(), id);
        return Result.ok();
    }

    @Operation(summary = "检查点赞状态")
    @GetMapping("/api/v1/scores/{id}/like/status")
    public Result<Boolean> status(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) return Result.ok(false);
        return Result.ok(likeService.isLiked(userId, id));
    }
}
