package com.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.warehouse.entity.Stock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface StockMapper extends BaseMapper<Stock> {

    /**
     * 原子性增加库存 (乐观锁方式防止并发超卖)
     */
    @Update("UPDATE stock SET quantity = quantity + #{delta}, updated_at = NOW() " +
            "WHERE product_id = #{productId} AND warehouse_id = #{warehouseId} AND quantity + #{delta} >= 0")
    int addStock(@Param("productId") Long productId,
                 @Param("warehouseId") Long warehouseId,
                 @Param("delta") int delta);
}
