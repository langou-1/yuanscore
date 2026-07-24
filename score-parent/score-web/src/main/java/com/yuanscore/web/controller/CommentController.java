package com.yuanscore.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yuanscore.common.dto.CommentCreateDTO;
import com.yuanscore.common.vo.CommentVO;
import com.yuanscore.service.service.CommentService;
import com.yuanscore.web.util.Result;
import com.yuanscore.web.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "评论")
@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "发表评论")
    @PostMapping("/api/v1/scores/{id}/comments")
    public Result<CommentVO> create(@PathVariable Long id, @Valid @RequestBody CommentCreateDTO dto) {
        return Result.ok(commentService.createComment(UserContext.getUserId(), id, dto.getContent()));
    }

    @Operation(summary = "评论列表")
    @GetMapping("/api/v1/scores/{id}/comments")
    public Result<IPage<CommentVO>> list(@PathVariable Long id,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        return Result.ok(commentService.listComments(id, page, size));
    }

    @Operation(summary = "删除评论")
    @DeleteMapping("/api/v1/comments/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.deleteComment(id, UserContext.getUserId(), false);
        return Result.ok();
    }
}
