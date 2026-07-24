package com.yuanscore.web.interceptor;

import com.yuanscore.web.util.JwtUtil;
import com.yuanscore.web.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String header = request.getHeader("Authorization");

        // Try to authenticate if token is present
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (jwtUtil.isTokenValid(token)) {
                UserContext.setUserId(jwtUtil.getUserId(token));
                UserContext.setUserRole(jwtUtil.getRole(token));
                return true;
            }
        }

        // GET requests are public — allow without auth
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // Non-GET without valid token → 401
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(401);
        try {
            response.getWriter().write("{\"code\":40100,\"message\":\"请先登录\",\"data\":null}");
        } catch (Exception ignored) {
        }
        return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
