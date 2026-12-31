package com.mzt.mall.controller;

import com.mzt.mall.common.Result;
import com.mzt.mall.dto.OrderCreateDTO;
import com.mzt.mall.entity.Order;
import com.mzt.mall.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<Order> create(@RequestParam(defaultValue = "1") Integer userId,
                                @Valid @RequestBody OrderCreateDTO dto) {
        return Result.success(orderService.create(userId, dto));
    }

    @GetMapping
    public Result<List<Order>> list(@RequestParam(defaultValue = "1") Integer userId) {
        return Result.success(orderService.listByUser(userId));
    }
}
