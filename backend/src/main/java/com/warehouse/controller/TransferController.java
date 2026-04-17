package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.dto.Result;
import com.warehouse.entity.TransferOrder;
import com.warehouse.interceptor.RequireRole;
import com.warehouse.service.TransferService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfer")
public class TransferController {

    @Autowired
    private TransferService transferService;

    @GetMapping("/list")
    public Result<Page<TransferOrder>> list(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size,
                                             @RequestParam(required = false) String status) {
        return Result.success(transferService.list(page, size, status));
    }

    @PostMapping
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<TransferOrder> create(@RequestBody TransferOrder order, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        return Result.success("调拨单创建成功", transferService.create(order, operatorId));
    }

    @PutMapping("/{id}/confirm")
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> confirm(@PathVariable Long id) {
        transferService.confirm(id);
        return Result.success("调拨完成,库存已更新");
    }

    @PutMapping("/{id}/cancel")
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> cancel(@PathVariable Long id) {
        transferService.cancel(id);
        return Result.success("调拨单已取消");
    }
}
