package com.warehouse.interceptor;

import java.lang.annotation.*;

/**
 * 角色权限注解 - 标注在Controller方法或类上
 * 用法: @RequireRole({"ADMIN", "KEEPER"})
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    String[] value();
}
