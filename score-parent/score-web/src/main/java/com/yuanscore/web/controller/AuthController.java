package com.yuanscore.web.controller;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuanscore.common.entity.User;
import com.yuanscore.service.mapper.UserMapper;
import com.yuanscore.web.util.JwtUtil;
import com.yuanscore.web.util.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "认证")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    @Operation(summary = "获取支持的OAuth平台")
    @GetMapping("/platforms")
    public Result<List<Map<String, String>>> getPlatforms() {
        return Result.ok(List.of(
                Map.of("platform", "qq", "name", "QQ登录"),
                Map.of("platform", "wechat", "name", "微信登录")
        ));
    }

    @Operation(summary = "获取OAuth授权URL")
    @GetMapping("/{platform}/authorize")
    public Result<Map<String, String>> authorize(@PathVariable String platform) {
        String redirectUri = "http://localhost:8080/api/v1/auth/" + platform + "/callback";
        String authorizeUrl = switch (platform) {
            case "qq" -> "https://graph.qq.com/oauth2.0/authorize?response_type=code&client_id=YOUR_QQ_APP_ID&redirect_uri=" + redirectUri + "&state=yuanscore";
            case "wechat" -> "https://open.weixin.qq.com/connect/qrconnect?appid=YOUR_WECHAT_APP_ID&redirect_uri=" + redirectUri + "&response_type=code&scope=snsapi_login&state=yuanscore";
            default -> throw new IllegalArgumentException("不支持的平台: " + platform);
        };
        return Result.ok(Map.of("authorizeUrl", authorizeUrl));
    }

    @Operation(summary = "OAuth回调")
    @GetMapping("/{platform}/callback")
    public void callback(@PathVariable String platform,
                         @RequestParam String code,
                         @RequestParam(required = false) String state,
                         jakarta.servlet.http.HttpServletResponse response) throws Exception {
        // For production: use JustAuth to exchange code for access_token and fetch user info
        // For dev: treat the code as a unique openId and auto-create user
        String openId = platform + "_" + (code.length() > 32 ? code.substring(0, 32) : code);

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getOpenId, openId)
                .eq(User::getPlatform, platform));

        if (user == null) {
            user = new User();
            user.setOpenId(openId);
            user.setPlatform(platform);
            user.setNickname(platform + "_用户_" + IdUtil.fastSimpleUUID().substring(0, 6));
            user.setRole("user");
            user.setStatus(1);
            userMapper.insert(user);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        String frontendUrl = "http://localhost:5173/auth/callback?token=" + token;
        response.sendRedirect(frontendUrl);
    }
}
