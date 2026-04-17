package com.warehouse.controller;

import com.warehouse.dto.Result;
import com.warehouse.interceptor.RequireRole;
import com.warehouse.service.ExportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/data")
public class DataController {

    @Autowired
    private ExportService exportService;

    // ==================== 导出 ====================

    @GetMapping("/export/products/excel")
    public void exportProductsExcel(HttpServletResponse response) throws Exception {
        exportService.exportProductsExcel(response);
    }

    @GetMapping("/export/products/csv")
    public void exportProductsCsv(HttpServletResponse response) throws Exception {
        exportService.exportProductsCsv(response);
    }

    @GetMapping("/export/inbound/excel")
    public void exportInboundExcel(HttpServletResponse response) throws Exception {
        exportService.exportInboundExcel(response);
    }

    @GetMapping("/export/stock/excel")
    public void exportStockExcel(HttpServletResponse response) throws Exception {
        exportService.exportStockExcel(response);
    }

    @GetMapping("/export/stock/pdf")
    public void exportStockPdf(HttpServletResponse response) throws Exception {
        exportService.exportStockPdf(response);
    }

    // ==================== 导入 ====================

    @PostMapping("/import/products")
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> importProducts(@RequestParam("file") MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            return Result.badRequest("请选择要导入的文件");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return Result.badRequest("仅支持Excel格式(.xlsx/.xls)");
        }
        int count = exportService.importProductsExcel(file);
        return Result.success("导入成功,共导入 " + count + " 条数据");
    }
}
