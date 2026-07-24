package com.yuanscore.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanscore.common.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
