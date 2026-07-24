package com.yuanscore.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuanscore.common.entity.Score;
import com.yuanscore.common.entity.UserLike;
import com.yuanscore.common.exception.BizException;
import com.yuanscore.common.exception.ErrorCode;
import com.yuanscore.service.mapper.ScoreMapper;
import com.yuanscore.service.mapper.UserLikeMapper;
import com.yuanscore.service.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final UserLikeMapper userLikeMapper;
    private final ScoreMapper scoreMapper;

    @Override
    @Transactional
    public void like(Long userId, Long scoreId) {
        Score score = scoreMapper.selectById(scoreId);
        if (score == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "乐谱不存在");
        }

        UserLike like = new UserLike();
        like.setUserId(userId);
        like.setScoreId(scoreId);

        try {
            userLikeMapper.insert(like);
        } catch (DuplicateKeyException e) {
            return;
        }

        Long count = userLikeMapper.selectCount(
                new LambdaQueryWrapper<UserLike>().eq(UserLike::getScoreId, scoreId));
        score.setLikeCount(count.intValue());
        scoreMapper.updateById(score);
    }

    @Override
    @Transactional
    public void unlike(Long userId, Long scoreId) {
        userLikeMapper.delete(new LambdaQueryWrapper<UserLike>()
                .eq(UserLike::getUserId, userId)
                .eq(UserLike::getScoreId, scoreId));

        Long count = userLikeMapper.selectCount(
                new LambdaQueryWrapper<UserLike>().eq(UserLike::getScoreId, scoreId));
        Score score = scoreMapper.selectById(scoreId);
        if (score != null) {
            score.setLikeCount(count.intValue());
            scoreMapper.updateById(score);
        }
    }

    @Override
    public boolean isLiked(Long userId, Long scoreId) {
        return userLikeMapper.exists(new LambdaQueryWrapper<UserLike>()
                .eq(UserLike::getUserId, userId)
                .eq(UserLike::getScoreId, scoreId));
    }
}
