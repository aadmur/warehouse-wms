package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.dto.Result;
import com.warehouse.entity.Product;
import com.warehouse.interceptor.RequireRole;
import com.warehouse.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    public Result<Page<Product>> list(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "20") int size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String category) {
        return Result.success(productService.list(page, size, keyword, category));
    }

    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        return Result.success(productService.getById(id));
    }

    @PostMapping
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> create(@RequestBody Product product) {
        productService.create(product);
        return Result.success("商品创建成功");
    }

    @PutMapping
    @RequireRole({"ADMIN", "KEEPER"})
    public Result<?> update(@RequestBody Product product) {
        productService.update(product);
        return Result.success("商品更新成功");
    }

    @DeleteMapping("/{id}")
    @RequireRole({"ADMIN"})
    public Result<?> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success("商品已停用");
    }
}
