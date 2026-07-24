package com.yuanscore.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuanscore.common.entity.Score;
import com.yuanscore.common.entity.Tag;
import com.yuanscore.common.entity.User;
import com.yuanscore.common.vo.StatsVO;
import com.yuanscore.service.mapper.ScoreMapper;
import com.yuanscore.service.mapper.TagMapper;
import com.yuanscore.service.mapper.UserMapper;
import com.yuanscore.web.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@io.swagger.v3.oas.annotations.tags.Tag(name = "统计")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class StatsController {

    private final ScoreMapper scoreMapper;
    private final UserMapper userMapper;
    private final TagMapper tagMapper;

    @Operation(summary = "站点统计")
    @GetMapping("/stats")
    public Result<StatsVO> stats() {
        StatsVO vo = new StatsVO();
        vo.setTotalScores(scoreMapper.selectCount(new LambdaQueryWrapper<Score>().eq(Score::getStatus, 1)));
        vo.setTotalUsers(userMapper.selectCount(new LambdaQueryWrapper<>()));
        vo.setTotalTags(tagMapper.selectCount(new LambdaQueryWrapper<>()));
        return Result.ok(vo);
    }
}
