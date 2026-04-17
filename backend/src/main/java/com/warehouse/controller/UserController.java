package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.dto.Result;
import com.warehouse.entity.User;
import com.warehouse.interceptor.RequireRole;
import com.warehouse.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /** 分页查询用户列表 (管理员) */
    @GetMapping("/list")
    @RequireRole({"ADMIN"})
    public Result<Page<User>> list(@RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "20") int size,
                                    @RequestParam(required = false) String keyword) {
        return Result.success(userService.listUsers(page, size, keyword));
    }

    /** 修改用户角色 (管理员) */
    @PutMapping("/{id}/role")
    @RequireRole({"ADMIN"})
    public Result<?> updateRole(@PathVariable Long id, @RequestParam String role) {
        if (!"ADMIN".equals(role) && !"KEEPER".equals(role) && !"VIEWER".equals(role)) {
            return Result.badRequest("无效的角色值");
        }
        userService.updateRole(id, role);
        return Result.success("角色修改成功");
    }

    /** 启用/禁用用户 (管理员) */
    @PutMapping("/{id}/status")
    @RequireRole({"ADMIN"})
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success(status == 1 ? "已启用" : "已禁用");
    }
}
