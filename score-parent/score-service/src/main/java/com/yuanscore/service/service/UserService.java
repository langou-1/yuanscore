package com.yuanscore.service.service;

import com.yuanscore.common.dto.UserProfileUpdateDTO;
import com.yuanscore.common.entity.User;
import com.yuanscore.common.vo.UserVO;

public interface UserService {
    User getUserById(Long id);
    UserVO getCurrentUser(Long userId);
    void updateProfile(Long userId, UserProfileUpdateDTO dto);
}
