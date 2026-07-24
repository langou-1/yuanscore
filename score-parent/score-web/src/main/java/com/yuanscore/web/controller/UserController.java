package com.yuanscore.web.controller;

import com.yuanscore.common.dto.UserProfileUpdateDTO;
import com.yuanscore.common.vo.UserVO;
import com.yuanscore.service.service.UserService;
import com.yuanscore.web.util.Result;
import com.yuanscore.web.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户")
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "当前用户信息")
    @GetMapping("/me")
    public Result<UserVO> currentUser() {
        return Result.ok(userService.getCurrentUser(UserContext.getUserId()));
    }

    @Operation(summary = "更新个人信息")
    @PutMapping("/me")
    public Result<Void> updateProfile(@RequestBody UserProfileUpdateDTO dto) {
        userService.updateProfile(UserContext.getUserId(), dto);
        return Result.ok();
    }

    @Operation(summary = "用户公开信息")
    @GetMapping("/{id}")
    public Result<UserVO> userProfile(@PathVariable Long id) {
        return Result.ok(userService.getCurrentUser(id));
    }
}
