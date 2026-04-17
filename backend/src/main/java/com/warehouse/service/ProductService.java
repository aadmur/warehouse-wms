package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.entity.Product;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    public Page<Product> list(int page, int size, String keyword, String category) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Product::getName, keyword)
                    .or().like(Product::getCode, keyword)
                    .or().like(Product::getBarcode, keyword));
        }
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Product::getCategory, category);
        }
        wrapper.eq(Product::getStatus, 1);
        wrapper.orderByDesc(Product::getUpdatedAt);
        return productMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public Product getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    public void create(Product product) {
        Long count = productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getCode, product.getCode()));
        if (count > 0) {
            throw new BusinessException("商品编码已存在");
        }
        productMapper.insert(product);
    }

    public void update(Product product) {
        Product existing = productMapper.selectById(product.getId());
        if (existing == null) {
            throw new BusinessException("商品不存在");
        }
        // 检查编码是否与其他商品冲突
        Long count = productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getCode, product.getCode())
                        .ne(Product::getId, product.getId()));
        if (count > 0) {
            throw new BusinessException("商品编码已被其他商品使用");
        }
        productMapper.updateById(product);
    }

    public void delete(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        product.setStatus(0); // 软删除
        productMapper.updateById(product);
    }
}
