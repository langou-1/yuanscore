package com.yuanscore.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanscore.common.entity.Comment;
import com.yuanscore.common.entity.Score;
import com.yuanscore.common.vo.ScoreVO;
import com.yuanscore.service.mapper.CommentMapper;
import com.yuanscore.service.mapper.ScoreMapper;
import com.yuanscore.service.service.ScoreService;
import com.yuanscore.web.util.Result;
import com.yuanscore.web.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理后台")
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ScoreMapper scoreMapper;
    private final ScoreService scoreService;
    private final CommentMapper commentMapper;

    @Operation(summary = "管理乐谱列表")
    @GetMapping("/scores")
    public Result<IPage<Score>> listScores(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int size,
                                            @RequestParam(required = false) String keyword) {
        Page<Score> p = new Page<>(page, size);
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Score::getTitle, keyword);
        }
        wrapper.orderByDesc(Score::getCreatedAt);
        return Result.ok(scoreMapper.selectPage(p, wrapper));
    }

    @Operation(summary = "管理编辑乐谱")
    @PutMapping("/scores/{id}")
    public Result<Void> updateScore(@PathVariable Long id, @RequestBody Score score) {
        scoreMapper.updateById(score);
        return Result.ok();
    }

    @Operation(summary = "管理删除乐谱")
    @DeleteMapping("/scores/{id}")
    public Result<Void> deleteScore(@PathVariable Long id) {
        scoreService.deleteScore(id, UserContext.getUserId());
        return Result.ok();
    }

    @Operation(summary = "管理评论列表")
    @GetMapping("/comments")
    public Result<IPage<Comment>> listComments(@RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        Page<Comment> p = new Page<>(page, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .orderByDesc(Comment::getCreatedAt);
        return Result.ok(commentMapper.selectPage(p, wrapper));
    }

    @Operation(summary = "管理删除评论")
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment != null) {
            comment.setStatus(0);
            commentMapper.updateById(comment);
        }
        return Result.ok();
    }
}
