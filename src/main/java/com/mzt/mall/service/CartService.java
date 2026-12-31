package com.mzt.mall.service;

import com.mzt.mall.common.BusinessException;
import com.mzt.mall.dto.CartAddDTO;
import com.mzt.mall.entity.CartItem;
import com.mzt.mall.entity.Product;
import com.mzt.mall.mapper.CartItemMapper;
import com.mzt.mall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;

    public List<CartItem> list(Integer userId) {
        return cartItemMapper.selectByUserId(userId);
    }

    /**
     * 加入购物车：已存在则累加数量，不存在则新增
     */
    public void add(Integer userId, CartAddDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }

        CartItem exist = cartItemMapper.selectByUserAndProduct(userId, dto.getProductId());
        int totalQuantity = dto.getQuantity() + (exist == null ? 0 : exist.getQuantity());
        if (totalQuantity > product.getStock()) {
            throw new BusinessException("商品库存不足");
        }

        if (exist == null) {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(dto.getProductId());
            item.setQuantity(dto.getQuantity());
            item.setCreateTime(LocalDateTime.now());
            cartItemMapper.insert(item);
        } else {
            cartItemMapper.updateQuantity(exist.getId(), userId, totalQuantity);
        }
    }

    public void updateQuantity(Integer userId, Integer id, Integer quantity) {
        int rows = cartItemMapper.updateQuantity(id, userId, quantity);
        if (rows == 0) {
            throw new BusinessException(404, "购物车记录不存在");
        }
    }

    public void delete(Integer userId, Integer id) {
        int rows = cartItemMapper.deleteById(id, userId);
        if (rows == 0) {
            throw new BusinessException(404, "购物车记录不存在");
        }
    }
}
