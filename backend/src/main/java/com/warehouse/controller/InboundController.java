package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.dto.Result;
import com.warehouse.entity.InboundOrder;
import com.warehouse.interceptor.RequireRole;
import com.warehouse.service.InboundService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inbound")
public class InboundController {

    @Autowired
    private InboundService inboundService;

    @GetMapping("/list")
    public Result<Page<InboundOrder>> list(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int size,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) Long warehouseId) {
        return Result.success(inboundService.list(page, size, status, warehouseId));
    }

    @PostMapping
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<InboundOrder> create(@RequestBody InboundOrder order, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        return Result.success("入库单创建成功", inboundService.create(order, operatorId));
    }

    @PutMapping("/{id}/confirm")
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> confirm(@PathVariable Long id) {
        inboundService.confirm(id);
        return Result.success("入库确认成功,库存已更新");
    }

    @PutMapping("/{id}/cancel")
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> cancel(@PathVariable Long id) {
        inboundService.cancel(id);
        return Result.success("入库单已取消");
    }
}
