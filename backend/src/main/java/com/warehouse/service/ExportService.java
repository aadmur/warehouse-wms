package com.warehouse.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.opencsv.CSVWriter;
import com.warehouse.entity.*;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.*;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExportService {

    private static final Logger log = LoggerFactory.getLogger(ExportService.class);

    @Autowired private ProductMapper productMapper;
    @Autowired private StockMapper stockMapper;
    @Autowired private InboundOrderMapper inboundOrderMapper;
    @Autowired private OutboundOrderMapper outboundOrderMapper;
    @Autowired private InventoryCheckMapper inventoryCheckMapper;
    @Autowired private TransferOrderMapper transferOrderMapper;
    @Autowired private WarehouseMapper warehouseMapper;

    // ===================== Excel 导出 =====================

    @Data
    public static class ProductExcel {
        @ExcelProperty("商品编码")
        private String code;
        @ExcelProperty("商品名称")
        private String name;
        @ExcelProperty("分类")
        private String category;
        @ExcelProperty("品牌")
        private String brand;
        @ExcelProperty("规格型号")
        private String spec;
        @ExcelProperty("计量单位")
        private String unit;
        @ExcelProperty("参考价格")
        private String price;
        @ExcelProperty("最低库存")
        private Integer minStock;
        @ExcelProperty("条形码")
        private String barcode;
    }

    @Data
    public static class InboundExcel {
        @ExcelProperty("入库单号")
        private String orderNo;
        @ExcelProperty("商品ID")
        private Long productId;
        @ExcelProperty("仓库ID")
        private Long warehouseId;
        @ExcelProperty("入库数量")
        private Integer quantity;
        @ExcelProperty("单价")
        private String unitPrice;
        @ExcelProperty("总价")
        private String totalPrice;
        @ExcelProperty("供应商")
        private String supplier;
        @ExcelProperty("入库类型")
        private String type;
        @ExcelProperty("状态")
        private String status;
        @ExcelProperty("创建时间")
        private String createdAt;
    }

    @Data
    public static class StockExcel {
        @ExcelProperty("商品ID")
        private Long productId;
        @ExcelProperty("仓库ID")
        private Long warehouseId;
        @ExcelProperty("当前库存")
        private Integer quantity;
        @ExcelProperty("锁定数量")
        private Integer lockedQty;
    }

    /**
     * 导出商品列表为Excel
     */
    public void exportProductsExcel(HttpServletResponse response) throws IOException {
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1));

        List<ProductExcel> excelData = products.stream().map(p -> {
            ProductExcel e = new ProductExcel();
            e.setCode(p.getCode());
            e.setName(p.getName());
            e.setCategory(p.getCategory());
            e.setBrand(p.getBrand());
            e.setSpec(p.getSpec());
            e.setUnit(p.getUnit());
            e.setPrice(p.getPrice() != null ? p.getPrice().toString() : "");
            e.setMinStock(p.getMinStock());
            e.setBarcode(p.getBarcode());
            return e;
        }).toList();

        setExcelResponse(response, "商品列表");
        EasyExcel.write(response.getOutputStream(), ProductExcel.class)
                .sheet("商品列表").doWrite(excelData);
    }

    /**
     * 导出入库记录为Excel
     */
    public void exportInboundExcel(HttpServletResponse response) throws IOException {
        List<InboundOrder> orders = inboundOrderMapper.selectList(
                new LambdaQueryWrapper<InboundOrder>().orderByDesc(InboundOrder::getCreatedAt));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<InboundExcel> excelData = orders.stream().map(o -> {
            InboundExcel e = new InboundExcel();
            e.setOrderNo(o.getOrderNo());
            e.setProductId(o.getProductId());
            e.setWarehouseId(o.getWarehouseId());
            e.setQuantity(o.getQuantity());
            e.setUnitPrice(o.getUnitPrice() != null ? o.getUnitPrice().toString() : "");
            e.setTotalPrice(o.getTotalPrice() != null ? o.getTotalPrice().toString() : "");
            e.setSupplier(o.getSupplier());
            e.setType(o.getType());
            e.setStatus(o.getStatus());
            e.setCreatedAt(o.getCreatedAt() != null ? o.getCreatedAt().format(fmt) : "");
            return e;
        }).toList();

        setExcelResponse(response, "入库记录");
        EasyExcel.write(response.getOutputStream(), InboundExcel.class)
                .sheet("入库记录").doWrite(excelData);
    }

    /**
     * 导出库存为Excel
     */
    public void exportStockExcel(HttpServletResponse response) throws IOException {
        List<Stock> stocks = stockMapper.selectList(new LambdaQueryWrapper<>());

        List<StockExcel> excelData = stocks.stream().map(s -> {
            StockExcel e = new StockExcel();
            e.setProductId(s.getProductId());
            e.setWarehouseId(s.getWarehouseId());
            e.setQuantity(s.getQuantity());
            e.setLockedQty(s.getLockedQty());
            return e;
        }).toList();

        setExcelResponse(response, "库存数据");
        EasyExcel.write(response.getOutputStream(), StockExcel.class)
                .sheet("库存数据").doWrite(excelData);
    }

    // ===================== CSV 导出 =====================

    /**
     * 导出商品列表为CSV
     */
    public void exportProductsCsv(HttpServletResponse response) throws IOException {
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1));

        setCsvResponse(response, "商品列表");
        // 写入BOM头,确保Excel打开中文不乱码
        response.getOutputStream().write(new byte[]{(byte)0xEF, (byte)0xBB, (byte)0xBF});

        try (CSVWriter writer = new CSVWriter(new OutputStreamWriter(
                response.getOutputStream(), StandardCharsets.UTF_8))) {
            writer.writeNext(new String[]{"商品编码", "商品名称", "分类", "品牌", "规格", "单位", "价格", "最低库存", "条形码"});
            for (Product p : products) {
                writer.writeNext(new String[]{
                        p.getCode(), p.getName(), p.getCategory(), p.getBrand(),
                        p.getSpec(), p.getUnit(),
                        p.getPrice() != null ? p.getPrice().toString() : "",
                        String.valueOf(p.getMinStock()), p.getBarcode()
                });
            }
        }
    }

    // ===================== PDF 导出 =====================

    /**
     * 导出库存报表为PDF (支持中文)
     */
    public void exportStockPdf(HttpServletResponse response) throws IOException, DocumentException {
        List<Stock> stocks = stockMapper.selectList(new LambdaQueryWrapper<>());

        setPdfResponse(response, "库存报表");

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // 使用iText内置中文字体
        BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        Font titleFont = new Font(bfChinese, 18, Font.BOLD);
        Font headerFont = new Font(bfChinese, 11, Font.BOLD, BaseColor.WHITE);
        Font cellFont = new Font(bfChinese, 10, Font.NORMAL);

        // 标题
        Paragraph title = new Paragraph("库存报表", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(10f);
        document.add(title);

        // 生成日期
        Paragraph datePara = new Paragraph("生成时间: " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                cellFont);
        datePara.setAlignment(Element.ALIGN_RIGHT);
        datePara.setSpacingAfter(15f);
        document.add(datePara);

        // 表格
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2, 2, 2, 2});

        // 表头
        String[] headers = {"商品ID", "仓库ID", "当前库存", "锁定数量"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(new BaseColor(52, 73, 94));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(8f);
            table.addCell(cell);
        }

        // 数据行
        boolean alternate = false;
        for (Stock s : stocks) {
            BaseColor bgColor = alternate ? new BaseColor(245, 245, 245) : BaseColor.WHITE;
            addPdfCell(table, String.valueOf(s.getProductId()), cellFont, bgColor);
            addPdfCell(table, String.valueOf(s.getWarehouseId()), cellFont, bgColor);
            addPdfCell(table, String.valueOf(s.getQuantity()), cellFont, bgColor);
            addPdfCell(table, String.valueOf(s.getLockedQty()), cellFont, bgColor);
            alternate = !alternate;
        }

        document.add(table);
        document.close();
    }

    private void addPdfCell(PdfPTable table, String text, Font font, BaseColor bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(bgColor);
        cell.setPadding(6f);
        table.addCell(cell);
    }

    // ===================== Excel 导入 =====================

    /**
     * 导入商品(Excel)
     */
    public int importProductsExcel(MultipartFile file) throws IOException {
        List<Product> importList = new ArrayList<>();

        EasyExcel.read(file.getInputStream(), ProductExcel.class, new ReadListener<ProductExcel>() {
            @Override
            public void invoke(ProductExcel data, AnalysisContext context) {
                Product p = new Product();
                p.setCode(data.getCode());
                p.setName(data.getName());
                p.setCategory(data.getCategory());
                p.setBrand(data.getBrand());
                p.setSpec(data.getSpec());
                p.setUnit(data.getUnit() != null ? data.getUnit() : "个");
                if (data.getPrice() != null && !data.getPrice().isEmpty()) {
                    p.setPrice(new java.math.BigDecimal(data.getPrice()));
                }
                p.setMinStock(data.getMinStock() != null ? data.getMinStock() : 0);
                p.setBarcode(data.getBarcode());
                p.setStatus(1);
                importList.add(p);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                log.info("Excel解析完成,共{}条数据", importList.size());
            }
        }).sheet().doRead();

        int successCount = 0;
        for (Product p : importList) {
            try {
                // 跳过编码重复的
                Long count = productMapper.selectCount(
                        new LambdaQueryWrapper<Product>().eq(Product::getCode, p.getCode()));
                if (count == 0) {
                    productMapper.insert(p);
                    successCount++;
                }
            } catch (Exception e) {
                log.warn("导入商品失败: {}", p.getCode(), e);
            }
        }
        return successCount;
    }

    // ===================== 工具方法 =====================

    private void setExcelResponse(HttpServletResponse response, String fileName) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encoded = URLEncoder.encode(fileName + ".xlsx", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename=" + encoded);
    }

    private void setCsvResponse(HttpServletResponse response, String fileName) throws IOException {
        response.setContentType("text/csv;charset=utf-8");
        String encoded = URLEncoder.encode(fileName + ".csv", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename=" + encoded);
    }

    private void setPdfResponse(HttpServletResponse response, String fileName) throws IOException {
        response.setContentType("application/pdf");
        String encoded = URLEncoder.encode(fileName + ".pdf", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename=" + encoded);
    }
}
