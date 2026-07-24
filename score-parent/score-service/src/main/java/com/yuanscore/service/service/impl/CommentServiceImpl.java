package com.yuanscore.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanscore.common.entity.Comment;
import com.yuanscore.common.entity.Score;
import com.yuanscore.common.entity.User;
import com.yuanscore.common.enums.UserRoleEnum;
import com.yuanscore.common.exception.BizException;
import com.yuanscore.common.exception.ErrorCode;
import com.yuanscore.common.vo.CommentVO;
import com.yuanscore.common.vo.UserBriefVO;
import com.yuanscore.service.mapper.CommentMapper;
import com.yuanscore.service.mapper.ScoreMapper;
import com.yuanscore.service.mapper.UserMapper;
import com.yuanscore.service.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final ScoreMapper scoreMapper;

    @Override
    @Transactional
    public CommentVO createComment(Long userId, Long scoreId, String content) {
        Score score = scoreMapper.selectById(scoreId);
        if (score == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "乐谱不存在");
        }

        if (content == null || content.isBlank()) {
            throw new BizException(ErrorCode.PARAM_ERROR, "评论内容不能为空");
        }
        if (content.length() > 2000) {
            throw new BizException(ErrorCode.PARAM_ERROR, "评论内容最多2000字");
        }

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setScoreId(scoreId);
        comment.setContent(content);
        comment.setStatus(1);
        commentMapper.insert(comment);

        score.setCommentCount(score.getCommentCount() + 1);
        scoreMapper.updateById(score);

        return toVO(comment);
    }

    @Override
    public IPage<CommentVO> listComments(Long scoreId, int page, int size) {
        Page<Comment> p = new Page<>(page, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getScoreId, scoreId)
                .eq(Comment::getStatus, 1)
                .orderByAsc(Comment::getCreatedAt);

        IPage<Comment> commentPage = commentMapper.selectPage(p, wrapper);
        return commentPage.convert(this::toVO);
    }

    @Override
    public void deleteComment(Long commentId, Long userId, boolean isAdmin) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "评论不存在");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "用户不存在");
        }

        boolean isOwner = comment.getUserId().equals(userId);
        boolean isAdminUser = UserRoleEnum.ADMIN.getValue().equals(user.getRole()) || isAdmin;
        if (!isOwner && !isAdminUser) {
            throw new BizException(ErrorCode.FORBIDDEN, "无权删除此评论");
        }

        comment.setStatus(0);
        commentMapper.updateById(comment);

        Score score = scoreMapper.selectById(comment.getScoreId());
        if (score != null && score.getCommentCount() > 0) {
            score.setCommentCount(score.getCommentCount() - 1);
            scoreMapper.updateById(score);
        }
    }

    private CommentVO toVO(Comment comment) {
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setScoreId(comment.getScoreId());
        vo.setContent(comment.getContent());
        vo.setCreatedAt(comment.getCreatedAt());

        User user = userMapper.selectById(comment.getUserId());
        if (user != null) {
            UserBriefVO brief = new UserBriefVO();
            brief.setId(user.getId());
            brief.setNickname(user.getNickname());
            brief.setAvatarUrl(user.getAvatarUrl());
            vo.setUser(brief);
        }

        return vo;
    }
}
