package com.yuanscore.service.service.impl;

import cn.hutool.core.util.StrUtil;
import com.yuanscore.common.dto.UserProfileUpdateDTO;
import com.yuanscore.common.entity.User;
import com.yuanscore.common.exception.BizException;
import com.yuanscore.common.exception.ErrorCode;
import com.yuanscore.common.vo.UserVO;
import com.yuanscore.service.mapper.UserMapper;
import com.yuanscore.service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    @Override
    public UserVO getCurrentUser(Long userId) {
        User user = getUserById(userId);
        return toVO(user);
    }

    @Override
    public void updateProfile(Long userId, UserProfileUpdateDTO dto) {
        User user = getUserById(userId);

        if (StrUtil.isNotBlank(dto.getNickname())) {
            if (dto.getNickname().length() > 64) {
                throw new BizException(ErrorCode.PARAM_ERROR, "昵称最多64个字符");
            }
            user.setNickname(dto.getNickname());
        }
        if (dto.getAvatarUrl() != null) {
            user.setAvatarUrl(dto.getAvatarUrl());
        }

        userMapper.updateById(user);
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setPlatform(user.getPlatform());
        vo.setRole(user.getRole());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }
}
