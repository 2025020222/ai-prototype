package com.linxian.interceptor;

import com.linxian.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeUnauthorized(response, "请先登录");
            return false;
        }
        try {
            String token = authHeader.substring(7);
            Claims claims = jwtUtil.getClaims(token);
            Long userId = Long.valueOf(claims.getSubject());
            request.setAttribute("userId", userId);

            // /admin/** 路径需校验 ADMIN 角色
            String requestURI = request.getRequestURI();
            if (requestURI.startsWith("/admin/")) {
                String role = claims.get("role", String.class);
                if (!"ADMIN".equals(role)) {
                    writeForbidden(response, "权限不足，仅管理员可访问");
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            log.warn("Token校验失败: {}", e.getMessage());
            writeUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }
    }

    private void writeUnauthorized(HttpServletResponse response, String msg) {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        try {
            response.getWriter().write(
                    "{\"code\":401,\"message\":\"" + msg + "\",\"data\":null,\"count\":null}");
        } catch (Exception ignored) {
        }
    }

    private void writeForbidden(HttpServletResponse response, String msg) {
        response.setStatus(403);
        response.setContentType("application/json;charset=UTF-8");
        try {
            response.getWriter().write(
                    "{\"code\":403,\"message\":\"" + msg + "\",\"data\":null,\"count\":null}");
        } catch (Exception ignored) {
        }
    }
}
