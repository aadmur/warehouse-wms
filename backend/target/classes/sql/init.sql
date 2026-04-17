-- ============================================================
-- 公司库管系统 (Warehouse Management System) 数据库初始化脚本
-- 技术栈: MySQL 8.0+
-- 字符集: utf8mb4 (支持中文及特殊字符)
-- ============================================================

CREATE DATABASE IF NOT EXISTS `warehouse_wms`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `warehouse_wms`;

-- ============================================================
-- 1. 用户表
-- ============================================================
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username`    VARCHAR(50)  NOT NULL COMMENT '用户名(登录账号)',
  `password`    VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
  `real_name`   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `role`        ENUM('ADMIN','KEEPER','VIEWER') NOT NULL DEFAULT 'VIEWER' COMMENT '角色:管理员/仓管员/查看者',
  `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0-禁用 1-正常',
  `last_login`  DATETIME     DEFAULT NULL COMMENT '最后登录时间',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- ============================================================
-- 2. 仓库表
-- ============================================================
CREATE TABLE IF NOT EXISTS `warehouse` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name`        VARCHAR(100) NOT NULL COMMENT '仓库名称',
  `code`        VARCHAR(50)  NOT NULL COMMENT '仓库编码',
  `location`    VARCHAR(255) DEFAULT NULL COMMENT '仓库位置',
  `manager_id`  BIGINT       DEFAULT NULL COMMENT '仓库管理员ID',
  `capacity`    INT          DEFAULT 0 COMMENT '仓库容量',
  `remark`      VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0-停用 1-正常',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_manager` (`manager_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='仓库表';

-- ============================================================
-- 3. 商品/物料表
-- ============================================================
CREATE TABLE IF NOT EXISTS `product` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `code`         VARCHAR(50)  NOT NULL COMMENT '商品编码',
  `name`         VARCHAR(100) NOT NULL COMMENT '商品名称',
  `category`     VARCHAR(50)  DEFAULT NULL COMMENT '分类',
  `brand`        VARCHAR(50)  DEFAULT NULL COMMENT '品牌',
  `unit`         VARCHAR(20)  NOT NULL DEFAULT '个' COMMENT '计量单位',
  `spec`         VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
  `barcode`      VARCHAR(50)  DEFAULT NULL COMMENT '条形码',
  `min_stock`    INT          NOT NULL DEFAULT 0 COMMENT '最低库存预警值',
  `max_stock`    INT          NOT NULL DEFAULT 99999 COMMENT '最高库存上限',
  `price`        DECIMAL(12,2) DEFAULT 0.00 COMMENT '参考价格',
  `image`        VARCHAR(255) DEFAULT NULL COMMENT '商品图片URL',
  `remark`       VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:0-停用 1-正常',
  `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_name` (`name`),
  KEY `idx_category` (`category`),
  KEY `idx_barcode` (`barcode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品/物料表';

-- ============================================================
-- 4. 库存表 (商品 x 仓库 多对多)
-- ============================================================
CREATE TABLE IF NOT EXISTS `stock` (
  `id`            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id`    BIGINT   NOT NULL COMMENT '商品ID',
  `warehouse_id`  BIGINT   NOT NULL COMMENT '仓库ID',
  `quantity`       INT      NOT NULL DEFAULT 0 COMMENT '当前库存数量',
  `locked_qty`    INT      NOT NULL DEFAULT 0 COMMENT '锁定数量(已下单未出库)',
  `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_warehouse` (`product_id`, `warehouse_id`),
  KEY `idx_warehouse` (`warehouse_id`),
  KEY `idx_quantity` (`quantity`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存表';

-- ============================================================
-- 5. 入库单表
-- ============================================================
CREATE TABLE IF NOT EXISTS `inbound_order` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no`      VARCHAR(50)  NOT NULL COMMENT '入库单号',
  `product_id`    BIGINT       NOT NULL COMMENT '商品ID',
  `warehouse_id`  BIGINT       NOT NULL COMMENT '目标仓库ID',
  `quantity`      INT          NOT NULL COMMENT '入库数量',
  `unit_price`    DECIMAL(12,2) DEFAULT 0.00 COMMENT '入库单价',
  `total_price`   DECIMAL(12,2) DEFAULT 0.00 COMMENT '入库总价',
  `supplier`      VARCHAR(100) DEFAULT NULL COMMENT '供应商',
  `operator_id`   BIGINT       NOT NULL COMMENT '操作人ID',
  `type`          ENUM('PURCHASE','RETURN','OTHER') NOT NULL DEFAULT 'PURCHASE' COMMENT '入库类型',
  `status`        ENUM('PENDING','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  `remark`        VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `completed_at`  DATETIME     DEFAULT NULL COMMENT '完成时间',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_product` (`product_id`),
  KEY `idx_warehouse` (`warehouse_id`),
  KEY `idx_operator` (`operator_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入库单表';

-- ============================================================
-- 6. 出库单表
-- ============================================================
CREATE TABLE IF NOT EXISTS `outbound_order` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no`      VARCHAR(50)  NOT NULL COMMENT '出库单号',
  `product_id`    BIGINT       NOT NULL COMMENT '商品ID',
  `warehouse_id`  BIGINT       NOT NULL COMMENT '出库仓库ID',
  `quantity`      INT          NOT NULL COMMENT '出库数量',
  `unit_price`    DECIMAL(12,2) DEFAULT 0.00 COMMENT '出库单价',
  `total_price`   DECIMAL(12,2) DEFAULT 0.00 COMMENT '出库总价',
  `receiver`      VARCHAR(100) DEFAULT NULL COMMENT '领用人/客户',
  `department`    VARCHAR(100) DEFAULT NULL COMMENT '领用部门',
  `operator_id`   BIGINT       NOT NULL COMMENT '操作人ID',
  `type`          ENUM('SALE','REQUISITION','OTHER') NOT NULL DEFAULT 'REQUISITION' COMMENT '出库类型',
  `status`        ENUM('PENDING','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  `remark`        VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `completed_at`  DATETIME     DEFAULT NULL COMMENT '完成时间',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_product` (`product_id`),
  KEY `idx_warehouse` (`warehouse_id`),
  KEY `idx_operator` (`operator_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出库单表';

-- ============================================================
-- 7. 盘点单表
-- ============================================================
CREATE TABLE IF NOT EXISTS `inventory_check` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `check_no`      VARCHAR(50)  NOT NULL COMMENT '盘点单号',
  `warehouse_id`  BIGINT       NOT NULL COMMENT '盘点仓库ID',
  `product_id`    BIGINT       NOT NULL COMMENT '商品ID',
  `system_qty`    INT          NOT NULL COMMENT '系统库存数量',
  `actual_qty`    INT          NOT NULL COMMENT '实际盘点数量',
  `diff_qty`      INT          NOT NULL DEFAULT 0 COMMENT '差异数量(实际-系统)',
  `operator_id`   BIGINT       NOT NULL COMMENT '盘点人ID',
  `status`        ENUM('PENDING','CONFIRMED','ADJUSTED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  `remark`        VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `confirmed_at`  DATETIME     DEFAULT NULL COMMENT '确认时间',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_check_no` (`check_no`),
  KEY `idx_warehouse` (`warehouse_id`),
  KEY `idx_product` (`product_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='盘点单表';

-- ============================================================
-- 8. 调拨单表
-- ============================================================
CREATE TABLE IF NOT EXISTS `transfer_order` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `transfer_no`       VARCHAR(50)  NOT NULL COMMENT '调拨单号',
  `product_id`        BIGINT       NOT NULL COMMENT '商品ID',
  `from_warehouse_id` BIGINT       NOT NULL COMMENT '调出仓库ID',
  `to_warehouse_id`   BIGINT       NOT NULL COMMENT '调入仓库ID',
  `quantity`          INT          NOT NULL COMMENT '调拨数量',
  `operator_id`       BIGINT       NOT NULL COMMENT '操作人ID',
  `status`            ENUM('PENDING','IN_TRANSIT','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  `remark`            VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `completed_at`      DATETIME     DEFAULT NULL COMMENT '完成时间',
  `created_at`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_transfer_no` (`transfer_no`),
  KEY `idx_product` (`product_id`),
  KEY `idx_from_warehouse` (`from_warehouse_id`),
  KEY `idx_to_warehouse` (`to_warehouse_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='调拨单表';

-- ============================================================
-- 9. 操作日志表
-- ============================================================
CREATE TABLE IF NOT EXISTS `operation_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id`     BIGINT       NOT NULL COMMENT '操作人ID',
  `username`    VARCHAR(50)  NOT NULL COMMENT '操作人用户名',
  `action`      VARCHAR(50)  NOT NULL COMMENT '操作类型',
  `module`      VARCHAR(50)  NOT NULL COMMENT '操作模块',
  `target_id`   BIGINT       DEFAULT NULL COMMENT '操作目标ID',
  `detail`      TEXT         DEFAULT NULL COMMENT '操作详情(JSON)',
  `ip`          VARCHAR(50)  DEFAULT NULL COMMENT '操作IP',
  `user_agent`  VARCHAR(255) DEFAULT NULL COMMENT '客户端标识',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_action` (`action`),
  KEY `idx_module` (`module`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================================
-- 初始数据: 默认管理员 (密码: Admin@123 的BCrypt值)
-- ============================================================
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `role`, `status`)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6mS2a', '系统管理员', '13800000000', 'ADMIN', 1);

-- 默认仓库
INSERT INTO `warehouse` (`name`, `code`, `location`, `manager_id`, `capacity`, `status`)
VALUES ('主仓库', 'WH001', '公司一楼', 1, 10000, 1),
       ('备用仓库', 'WH002', '公司二楼', 1, 5000, 1);
