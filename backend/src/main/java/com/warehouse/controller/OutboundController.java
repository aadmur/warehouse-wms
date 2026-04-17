package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.dto.Result;
import com.warehouse.entity.OutboundOrder;
import com.warehouse.interceptor.RequireRole;
import com.warehouse.service.OutboundService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/outbound")
public class OutboundController {

    @Autowired
    private OutboundService outboundService;

    @GetMapping("/list")
    public Result<Page<OutboundOrder>> list(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false) Long warehouseId) {
        return Result.success(outboundService.list(page, size, status, warehouseId));
    }

    @PostMapping
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<OutboundOrder> create(@RequestBody OutboundOrder order, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        return Result.success("出库单创建成功", outboundService.create(order, operatorId));
    }

    @PutMapping("/{id}/confirm")
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> confirm(@PathVariable Long id) {
        outboundService.confirm(id);
        return Result.success("出库确认成功,库存已扣减");
    }

    @PutMapping("/{id}/cancel")
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> cancel(@PathVariable Long id) {
        outboundService.cancel(id);
        return Result.success("出库单已取消");
    }
}
