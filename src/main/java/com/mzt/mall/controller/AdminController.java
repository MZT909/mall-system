package com.mzt.mall.controller;

import com.mzt.mall.common.PageResult;
import com.mzt.mall.common.Result;
import com.mzt.mall.dto.AdminLoginDTO;
import com.mzt.mall.dto.ProductSaveDTO;
import com.mzt.mall.entity.Order;
import com.mzt.mall.entity.Product;
import com.mzt.mall.service.AdminService;
import com.mzt.mall.service.OrderService;
import com.mzt.mall.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 后台管理接口，除登录外都会被 AdminAuthInterceptor 拦截校验 token
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ProductService productService;
    private final OrderService orderService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody AdminLoginDTO dto) {
        return Result.success(adminService.login(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        adminService.logout(authorization);
        return Result.success();
    }

    // ==================== 商品管理 ====================

    @GetMapping("/products")
    public Result<PageResult<Product>> productPage(@RequestParam(required = false) String keyword,
                                                   @RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(productService.page(keyword, null, pageNum, pageSize));
    }

    @PostMapping("/products")
    public Result<Product> createProduct(@Valid @RequestBody ProductSaveDTO dto) {
        return Result.success(productService.create(dto));
    }

    @PutMapping("/products/{id}")
    public Result<Product> updateProduct(@PathVariable Integer id, @Valid @RequestBody ProductSaveDTO dto) {
        return Result.success(productService.update(id, dto));
    }

    @DeleteMapping("/products/{id}")
    public Result<Void> deleteProduct(@PathVariable Integer id) {
        productService.delete(id);
        return Result.success();
    }

    // ==================== 订单管理 ====================

    @GetMapping("/orders")
    public Result<PageResult<Order>> orderPage(@RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(orderService.pageAll(pageNum, pageSize));
    }

    @PutMapping("/orders/{id}/status")
    public Result<Void> updateOrderStatus(@PathVariable Integer id, @RequestParam Integer status) {
        orderService.updateStatus(id, status);
        return Result.success();
    }
}
