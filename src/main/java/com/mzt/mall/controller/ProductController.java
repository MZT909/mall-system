package com.mzt.mall.controller;

import com.mzt.mall.common.PageResult;
import com.mzt.mall.common.Result;
import com.mzt.mall.entity.Product;
import com.mzt.mall.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public Result<PageResult<Product>> page(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Integer categoryId,
                                            @RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(productService.page(keyword, categoryId, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Integer id) {
        return Result.success(productService.getDetail(id));
    }
}
