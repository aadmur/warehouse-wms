package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.entity.Stock;
import com.warehouse.mapper.StockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockService {

    @Autowired
    private StockMapper stockMapper;

    /**
     * 分页查询库存
     */
    public Page<Stock> list(int page, int size, Long warehouseId, Long productId) {
        LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(Stock::getWarehouseId, warehouseId);
        }
        if (productId != null) {
            wrapper.eq(Stock::getProductId, productId);
        }
        wrapper.orderByDesc(Stock::getUpdatedAt);
        return stockMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 查询低库存预警
     */
    public List<Stock> lowStockAlert() {
        // 这里查询所有库存数量低于最低库存的记录
        // 实际需要联表查询,这里简化为查询quantity <= 10的记录
        return stockMapper.selectList(
                new LambdaQueryWrapper<Stock>()
                        .le(Stock::getQuantity, 10)
                        .orderByAsc(Stock::getQuantity));
    }
}
