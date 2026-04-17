package com.warehouse.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warehouse.dto.Result;
import com.warehouse.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * JWT认证拦截器 + 角色权限控制
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 非Controller方法直接放行(如静态资源)
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 提取Token
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeError(response, 401, "未提供有效的认证令牌");
            return false;
        }

        String token = authHeader.substring(7);

        // 验证Token
        if (!jwtUtil.validateToken(token)) {
            writeError(response, 401, "认证令牌已过期或无效");
            return false;
        }

        // 将用户信息写入request属性供Controller使用
        Long userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);
        String role = jwtUtil.getRole(token);

        request.setAttribute("currentUserId", userId);
        request.setAttribute("currentUsername", username);
        request.setAttribute("currentRole", role);

        // 检查方法级别的权限注解
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        if (requireRole != null) {
            String[] allowedRoles = requireRole.value();
            boolean hasPermission = false;
            for (String allowedRole : allowedRoles) {
                if (allowedRole.equals(role)) {
                    hasPermission = true;
                    break;
                }
            }
            if (!hasPermission) {
                writeError(response, 403, "您没有权限执行此操作");
                return false;
            }
        }

        return true;
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = status == 401 ? Result.unauthorized(message) : Result.forbidden(message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
