package com.warehouse.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 单号生成工具 - 线程安全
 */
public class OrderNoUtil {
    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 生成唯一单号
     * @param prefix 前缀 (RK=入库, CK=出库, PD=盘点, DB=调拨)
     */
    public static String generate(String prefix) {
        String time = LocalDateTime.now().format(FMT);
        int seq = COUNTER.incrementAndGet() % 10000;
        return String.format("%s%s%04d", prefix, time, seq);
    }
}
