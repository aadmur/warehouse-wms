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
public class OutboundService {

    @Autowired
    private OutboundOrderMapper outboundOrderMapper;
    @Autowired
    private StockMapper stockMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private WarehouseMapper warehouseMapper;

    public Page<OutboundOrder> list(int page, int size, String status, Long warehouseId) {
        LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(OutboundOrder::getStatus, status);
        }
        if (warehouseId != null) {
            wrapper.eq(OutboundOrder::getWarehouseId, warehouseId);
        }
        wrapper.orderByDesc(OutboundOrder::getCreatedAt);
        return outboundOrderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 创建出库单
     */
    @Transactional(rollbackFor = Exception.class)
    public OutboundOrder create(OutboundOrder order, Long operatorId) {
        Product product = productMapper.selectById(order.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        Warehouse warehouse = warehouseMapper.selectById(order.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        if (order.getQuantity() <= 0) {
            throw new BusinessException("出库数量必须大于0");
        }

        // 校验库存充足
        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getProductId, order.getProductId())
                        .eq(Stock::getWarehouseId, order.getWarehouseId()));
        if (stock == null || stock.getQuantity() < order.getQuantity()) {
            throw new BusinessException("库存不足,当前可用库存: " +
                    (stock == null ? 0 : stock.getQuantity()));
        }

        order.setOrderNo(OrderNoUtil.generate("CK"));
        order.setOperatorId(operatorId);
        order.setStatus("PENDING");
        if (order.getUnitPrice() != null && order.getQuantity() != null) {
            order.setTotalPrice(order.getUnitPrice().multiply(
                    new java.math.BigDecimal(order.getQuantity())));
        }
        outboundOrderMapper.insert(order);
        return order;
    }

    /**
     * 确认出库 - 减少库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long orderId) {
        OutboundOrder order = outboundOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("出库单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("该出库单状态不允许确认");
        }

        // 原子扣减库存(负数)
        int rows = stockMapper.addStock(order.getProductId(),
                order.getWarehouseId(), -order.getQuantity());
        if (rows == 0) {
            throw new BusinessException("库存不足或更新失败");
        }

        order.setStatus("COMPLETED");
        order.setCompletedAt(LocalDateTime.now());
        outboundOrderMapper.updateById(order);
    }

    /**
     * 取消出库单
     */
    public void cancel(Long orderId) {
        OutboundOrder order = outboundOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("出库单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("只能取消待处理的出库单");
        }
        order.setStatus("CANCELLED");
        outboundOrderMapper.updateById(order);
    }
}
