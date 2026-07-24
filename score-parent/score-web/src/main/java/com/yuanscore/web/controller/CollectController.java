package com.yuanscore.web.controller;

import com.yuanscore.service.service.CollectService;
import com.yuanscore.web.util.Result;
import com.yuanscore.web.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "收藏")
@RestController
@RequiredArgsConstructor
public class CollectController {

    private final CollectService collectService;

    @Operation(summary = "收藏")
    @PostMapping("/api/v1/scores/{id}/collect")
    public Result<Void> collect(@PathVariable Long id) {
        collectService.collect(UserContext.getUserId(), id);
        return Result.ok();
    }

    @Operation(summary = "取消收藏")
    @DeleteMapping("/api/v1/scores/{id}/collect")
    public Result<Void> uncollect(@PathVariable Long id) {
        collectService.uncollect(UserContext.getUserId(), id);
        return Result.ok();
    }

    @Operation(summary = "检查收藏状态")
    @GetMapping("/api/v1/scores/{id}/collect/status")
    public Result<Boolean> status(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) return Result.ok(false);
        return Result.ok(collectService.isCollected(userId, id));
    }
}
