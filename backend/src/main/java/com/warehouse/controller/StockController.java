package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.dto.Result;
import com.warehouse.entity.Stock;
import com.warehouse.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stock")
public class StockController {

    @Autowired
    private StockService stockService;

    @GetMapping("/list")
    public Result<Page<Stock>> list(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "20") int size,
                                     @RequestParam(required = false) Long warehouseId,
                                     @RequestParam(required = false) Long productId) {
        return Result.success(stockService.list(page, size, warehouseId, productId));
    }

    /** 低库存预警 */
    @GetMapping("/alert")
    public Result<List<Stock>> lowStockAlert() {
        return Result.success(stockService.lowStockAlert());
    }
}
