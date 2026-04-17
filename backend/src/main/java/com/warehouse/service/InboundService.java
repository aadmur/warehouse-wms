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
public class InboundService {

    @Autowired
    private InboundOrderMapper inboundOrderMapper;
    @Autowired
    private StockMapper stockMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private WarehouseMapper warehouseMapper;

    public Page<InboundOrder> list(int page, int size, String status, Long warehouseId) {
        LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(InboundOrder::getStatus, status);
        }
        if (warehouseId != null) {
            wrapper.eq(InboundOrder::getWarehouseId, warehouseId);
        }
        wrapper.orderByDesc(InboundOrder::getCreatedAt);
        return inboundOrderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 创建入库单
     */
    @Transactional(rollbackFor = Exception.class)
    public InboundOrder create(InboundOrder order, Long operatorId) {
        // 校验商品存在
        Product product = productMapper.selectById(order.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        // 校验仓库存在
        Warehouse warehouse = warehouseMapper.selectById(order.getWarehouseId());
        if (warehouse == null) {
            throw new BusinessException("仓库不存在");
        }
        if (order.getQuantity() <= 0) {
            throw new BusinessException("入库数量必须大于0");
        }

        order.setOrderNo(OrderNoUtil.generate("RK"));
        order.setOperatorId(operatorId);
        order.setStatus("PENDING");
        if (order.getUnitPrice() != null && order.getQuantity() != null) {
            order.setTotalPrice(order.getUnitPrice().multiply(
                    new java.math.BigDecimal(order.getQuantity())));
        }
        inboundOrderMapper.insert(order);
        return order;
    }

    /**
     * 确认入库 - 增加库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long orderId) {
        InboundOrder order = inboundOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("入库单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("该入库单状态不允许确认");
        }

        // 更新或新建库存记录
        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getProductId, order.getProductId())
                        .eq(Stock::getWarehouseId, order.getWarehouseId()));

        if (stock == null) {
            stock = new Stock();
            stock.setProductId(order.getProductId());
            stock.setWarehouseId(order.getWarehouseId());
            stock.setQuantity(order.getQuantity());
            stock.setLockedQty(0);
            stockMapper.insert(stock);
        } else {
            int rows = stockMapper.addStock(order.getProductId(),
                    order.getWarehouseId(), order.getQuantity());
            if (rows == 0) {
                throw new BusinessException("库存更新失败,请重试");
            }
        }

        // 更新入库单状态
        order.setStatus("COMPLETED");
        order.setCompletedAt(LocalDateTime.now());
        inboundOrderMapper.updateById(order);
    }

    /**
     * 取消入库单
     */
    public void cancel(Long orderId) {
        InboundOrder order = inboundOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("入库单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("只能取消待处理的入库单");
        }
        order.setStatus("CANCELLED");
        inboundOrderMapper.updateById(order);
    }
}
