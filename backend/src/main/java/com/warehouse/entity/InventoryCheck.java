package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inventory_check")
public class InventoryCheck {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String checkNo;
    private Long warehouseId;
    private Long productId;
    private Integer systemQty;
    private Integer actualQty;
    private Integer diffQty;
    private Long operatorId;
    private String status;     // PENDING, CONFIRMED, ADJUSTED
    private String remark;
    private LocalDateTime confirmedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
