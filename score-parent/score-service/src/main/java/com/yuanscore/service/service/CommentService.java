package com.yuanscore.service.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yuanscore.common.vo.CommentVO;

public interface CommentService {
    CommentVO createComment(Long userId, Long scoreId, String content);
    IPage<CommentVO> listComments(Long scoreId, int page, int size);
    void deleteComment(Long commentId, Long userId, boolean isAdmin);
}
