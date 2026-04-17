package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.dto.Result;
import com.warehouse.entity.InventoryCheck;
import com.warehouse.interceptor.RequireRole;
import com.warehouse.service.InventoryCheckService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryCheckController {

    @Autowired
    private InventoryCheckService checkService;

    @GetMapping("/list")
    public Result<Page<InventoryCheck>> list(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "20") int size,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(required = false) Long warehouseId) {
        return Result.success(checkService.list(page, size, status, warehouseId));
    }

    @PostMapping
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<InventoryCheck> create(@RequestBody InventoryCheck check, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        return Result.success("盘点单创建成功", checkService.create(check, operatorId));
    }

    /** 仅确认,不调整库存 */
    @PutMapping("/{id}/confirm")
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> confirm(@PathVariable Long id) {
        checkService.confirm(id);
        return Result.success("盘点已确认");
    }

    /** 确认并根据实盘数调整库存 */
    @PutMapping("/{id}/adjust")
    @RequireRole({"ADMIN"})
    public Result<?> adjust(@PathVariable Long id) {
        checkService.confirmAndAdjust(id);
        return Result.success("盘点已确认,库存已调整");
    }
}
