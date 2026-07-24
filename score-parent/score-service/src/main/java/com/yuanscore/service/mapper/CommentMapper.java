package com.yuanscore.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanscore.common.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
