package com.yuanscore.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuanscore.common.entity.Score;
import com.yuanscore.common.entity.UserCollect;
import com.yuanscore.common.exception.BizException;
import com.yuanscore.common.exception.ErrorCode;
import com.yuanscore.service.mapper.ScoreMapper;
import com.yuanscore.service.mapper.UserCollectMapper;
import com.yuanscore.service.service.CollectService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CollectServiceImpl implements CollectService {

    private final UserCollectMapper userCollectMapper;
    private final ScoreMapper scoreMapper;

    @Override
    @Transactional
    public void collect(Long userId, Long scoreId) {
        Score score = scoreMapper.selectById(scoreId);
        if (score == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "乐谱不存在");
        }

        UserCollect collect = new UserCollect();
        collect.setUserId(userId);
        collect.setScoreId(scoreId);

        try {
            userCollectMapper.insert(collect);
        } catch (DuplicateKeyException e) {
            return;
        }

        Long count = userCollectMapper.selectCount(
                new LambdaQueryWrapper<UserCollect>().eq(UserCollect::getScoreId, scoreId));
        score.setCollectCount(count.intValue());
        scoreMapper.updateById(score);
    }

    @Override
    @Transactional
    public void uncollect(Long userId, Long scoreId) {
        userCollectMapper.delete(new LambdaQueryWrapper<UserCollect>()
                .eq(UserCollect::getUserId, userId)
                .eq(UserCollect::getScoreId, scoreId));

        Long count = userCollectMapper.selectCount(
                new LambdaQueryWrapper<UserCollect>().eq(UserCollect::getScoreId, scoreId));
        Score score = scoreMapper.selectById(scoreId);
        if (score != null) {
            score.setCollectCount(count.intValue());
            scoreMapper.updateById(score);
        }
    }

    @Override
    public boolean isCollected(Long userId, Long scoreId) {
        return userCollectMapper.exists(new LambdaQueryWrapper<UserCollect>()
                .eq(UserCollect::getUserId, userId)
                .eq(UserCollect::getScoreId, scoreId));
    }
}
