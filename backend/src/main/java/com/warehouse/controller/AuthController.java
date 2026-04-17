package com.warehouse.controller;

import com.warehouse.dto.*;
import com.warehouse.entity.User;
import com.warehouse.interceptor.RequireRole;
import com.warehouse.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /** 用户注册 */
    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterRequest req) {
        userService.register(req);
        return Result.success("注册成功");
    }

    /** 用户登录 */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        LoginResponse resp = userService.login(req);
        return Result.success("登录成功", resp);
    }

    /** 刷新Token */
    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@RequestBody String refreshToken) {
        LoginResponse resp = userService.refreshToken(refreshToken);
        return Result.success(resp);
    }

    /** 获取当前用户信息 */
    @GetMapping("/info")
    public Result<User> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        User user = userService.getUserInfo(userId);
        return Result.success(user);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<?> changePassword(HttpServletRequest request,
                                     @RequestParam String oldPassword,
                                     @RequestParam String newPassword) {
        Long userId = (Long) request.getAttribute("currentUserId");
        userService.changePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功");
    }
}
