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
public class TransferService {

    @Autowired
    private TransferOrderMapper transferOrderMapper;
    @Autowired
    private StockMapper stockMapper;
    @Autowired
    private WarehouseMapper warehouseMapper;
    @Autowired
    private ProductMapper productMapper;

    public Page<TransferOrder> list(int page, int size, String status) {
        LambdaQueryWrapper<TransferOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(TransferOrder::getStatus, status);
        }
        wrapper.orderByDesc(TransferOrder::getCreatedAt);
        return transferOrderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 创建调拨单
     */
    @Transactional(rollbackFor = Exception.class)
    public TransferOrder create(TransferOrder order, Long operatorId) {
        if (order.getFromWarehouseId().equals(order.getToWarehouseId())) {
            throw new BusinessException("调出仓库和调入仓库不能相同");
        }
        if (order.getQuantity() <= 0) {
            throw new BusinessException("调拨数量必须大于0");
        }

        // 校验实体存在
        if (productMapper.selectById(order.getProductId()) == null) {
            throw new BusinessException("商品不存在");
        }
        if (warehouseMapper.selectById(order.getFromWarehouseId()) == null) {
            throw new BusinessException("调出仓库不存在");
        }
        if (warehouseMapper.selectById(order.getToWarehouseId()) == null) {
            throw new BusinessException("调入仓库不存在");
        }

        // 校验调出仓库库存
        Stock fromStock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getProductId, order.getProductId())
                        .eq(Stock::getWarehouseId, order.getFromWarehouseId()));
        if (fromStock == null || fromStock.getQuantity() < order.getQuantity()) {
            throw new BusinessException("调出仓库库存不足");
        }

        order.setTransferNo(OrderNoUtil.generate("DB"));
        order.setOperatorId(operatorId);
        order.setStatus("PENDING");
        transferOrderMapper.insert(order);
        return order;
    }

    /**
     * 确认调拨 - 调出仓减库存,调入仓加库存
     */
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long orderId) {
        TransferOrder order = transferOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("调拨单不存在");
        }
        if (!"PENDING".equals(order.getStatus()) && !"IN_TRANSIT".equals(order.getStatus())) {
            throw new BusinessException("该调拨单状态不允许确认");
        }

        // 调出仓减库存
        int rows = stockMapper.addStock(order.getProductId(),
                order.getFromWarehouseId(), -order.getQuantity());
        if (rows == 0) {
            throw new BusinessException("调出仓库库存不足");
        }

        // 调入仓加库存
        Stock toStock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getProductId, order.getProductId())
                        .eq(Stock::getWarehouseId, order.getToWarehouseId()));

        if (toStock == null) {
            toStock = new Stock();
            toStock.setProductId(order.getProductId());
            toStock.setWarehouseId(order.getToWarehouseId());
            toStock.setQuantity(order.getQuantity());
            toStock.setLockedQty(0);
            stockMapper.insert(toStock);
        } else {
            stockMapper.addStock(order.getProductId(),
                    order.getToWarehouseId(), order.getQuantity());
        }

        order.setStatus("COMPLETED");
        order.setCompletedAt(LocalDateTime.now());
        transferOrderMapper.updateById(order);
    }

    /**
     * 取消调拨单
     */
    public void cancel(Long orderId) {
        TransferOrder order = transferOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("调拨单不存在");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("只能取消待处理的调拨单");
        }
        order.setStatus("CANCELLED");
        transferOrderMapper.updateById(order);
    }
}
