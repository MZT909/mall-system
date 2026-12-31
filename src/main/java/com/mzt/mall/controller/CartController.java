package com.mzt.mall.controller;

import com.mzt.mall.common.Result;
import com.mzt.mall.dto.CartAddDTO;
import com.mzt.mall.dto.CartUpdateDTO;
import com.mzt.mall.entity.CartItem;
import com.mzt.mall.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public Result<List<CartItem>> list(@RequestParam(defaultValue = "1") Integer userId) {
        return Result.success(cartService.list(userId));
    }

    @PostMapping
    public Result<Void> add(@RequestParam(defaultValue = "1") Integer userId,
                            @Valid @RequestBody CartAddDTO dto) {
        cartService.add(userId, dto);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateQuantity(@PathVariable Integer id,
                                       @RequestParam(defaultValue = "1") Integer userId,
                                       @Valid @RequestBody CartUpdateDTO dto) {
        cartService.updateQuantity(userId, id, dto.getQuantity());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id,
                               @RequestParam(defaultValue = "1") Integer userId) {
        cartService.delete(userId, id);
        return Result.success();
    }
}
