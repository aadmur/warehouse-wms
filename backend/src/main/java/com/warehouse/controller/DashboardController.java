package com.warehouse.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.warehouse.dto.Result;
import com.warehouse.entity.*;
import com.warehouse.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 首页仪表盘数据
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private StockMapper stockMapper;
    @Autowired
    private InboundOrderMapper inboundOrderMapper;
    @Autowired
    private OutboundOrderMapper outboundOrderMapper;
    @Autowired
    private InventoryCheckMapper inventoryCheckMapper;
    @Autowired
    private TransferOrderMapper transferOrderMapper;
    @Autowired
    private WarehouseMapper warehouseMapper;

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        Map<String, Object> data = new HashMap<>();

        // 商品总数
        data.put("productCount", productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)));

        // 仓库总数
        data.put("warehouseCount", warehouseMapper.selectCount(
                new LambdaQueryWrapper<Warehouse>().eq(Warehouse::getStatus, 1)));

        // 今日入库单数
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        data.put("todayInbound", inboundOrderMapper.selectCount(
                new LambdaQueryWrapper<InboundOrder>().ge(InboundOrder::getCreatedAt, todayStart)));

        // 今日出库单数
        data.put("todayOutbound", outboundOrderMapper.selectCount(
                new LambdaQueryWrapper<OutboundOrder>().ge(OutboundOrder::getCreatedAt, todayStart)));

        // 待处理入库
        data.put("pendingInbound", inboundOrderMapper.selectCount(
                new LambdaQueryWrapper<InboundOrder>().eq(InboundOrder::getStatus, "PENDING")));

        // 待处理出库
        data.put("pendingOutbound", outboundOrderMapper.selectCount(
                new LambdaQueryWrapper<OutboundOrder>().eq(OutboundOrder::getStatus, "PENDING")));

        // 待处理盘点
        data.put("pendingCheck", inventoryCheckMapper.selectCount(
                new LambdaQueryWrapper<InventoryCheck>().eq(InventoryCheck::getStatus, "PENDING")));

        // 低库存预警数量
        data.put("lowStockCount", stockMapper.selectCount(
                new LambdaQueryWrapper<Stock>().le(Stock::getQuantity, 10)));

        return Result.success(data);
    }
}
