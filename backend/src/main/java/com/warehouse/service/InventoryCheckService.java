package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.entity.*;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.*;
import com.warehouse.util.OrderNoUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class InventoryCheckService {

    @Autowired
    private InventoryCheckMapper checkMapper;
    @Autowired
    private StockMapper stockMapper;
    @Autowired
    private ProductMapper productMapper;

    public Page<InventoryCheck> list(int page, int size, String status, Long warehouseId) {
        LambdaQueryWrapper<InventoryCheck> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(InventoryCheck::getStatus, status);
        }
        if (warehouseId != null) {
            wrapper.eq(InventoryCheck::getWarehouseId, warehouseId);
        }
        wrapper.orderByDesc(InventoryCheck::getCreatedAt);
        return checkMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 创建盘点单
     */
    @Transactional(rollbackFor = Exception.class)
    public InventoryCheck create(InventoryCheck check, Long operatorId) {
        // 获取系统库存
        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getProductId, check.getProductId())
                        .eq(Stock::getWarehouseId, check.getWarehouseId()));

        int systemQty = (stock == null) ? 0 : stock.getQuantity();

        check.setCheckNo(OrderNoUtil.generate("PD"));
        check.setOperatorId(operatorId);
        check.setSystemQty(systemQty);
        check.setDiffQty(check.getActualQty() - systemQty);
        check.setStatus("PENDING");
        checkMapper.insert(check);
        return check;
    }

    /**
     * 确认盘点 - 不调整库存,仅标记确认
     */
    public void confirm(Long checkId) {
        InventoryCheck check = checkMapper.selectById(checkId);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (!"PENDING".equals(check.getStatus())) {
            throw new BusinessException("该盘点单已处理");
        }
        check.setStatus("CONFIRMED");
        check.setConfirmedAt(LocalDateTime.now());
        checkMapper.updateById(check);
    }

    /**
     * 确认并调整库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirmAndAdjust(Long checkId) {
        InventoryCheck check = checkMapper.selectById(checkId);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (!"PENDING".equals(check.getStatus())) {
            throw new BusinessException("该盘点单已处理");
        }

        // 调整库存至实际数量
        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getProductId, check.getProductId())
                        .eq(Stock::getWarehouseId, check.getWarehouseId()));

        if (stock == null) {
            stock = new Stock();
            stock.setProductId(check.getProductId());
            stock.setWarehouseId(check.getWarehouseId());
            stock.setQuantity(check.getActualQty());
            stock.setLockedQty(0);
            stockMapper.insert(stock);
        } else {
            stock.setQuantity(check.getActualQty());
            stockMapper.updateById(stock);
        }

        check.setStatus("ADJUSTED");
        check.setConfirmedAt(LocalDateTime.now());
        checkMapper.updateById(check);
    }
}
