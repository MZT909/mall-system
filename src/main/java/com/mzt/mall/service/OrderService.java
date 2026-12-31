package com.mzt.mall.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.mzt.mall.common.BusinessException;
import com.mzt.mall.common.PageResult;
import com.mzt.mall.dto.OrderCreateDTO;
import com.mzt.mall.entity.CartItem;
import com.mzt.mall.entity.Order;
import com.mzt.mall.entity.OrderItem;
import com.mzt.mall.entity.Product;
import com.mzt.mall.mapper.CartItemMapper;
import com.mzt.mall.mapper.OrderItemMapper;
import com.mzt.mall.mapper.OrderMapper;
import com.mzt.mall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;

    /**
     * 提交订单：校验库存 -> 扣减库存 -> 创建订单和订单明细 -> 清空购物车
     * 整个方法在一个事务中，任何一步失败都会回滚
     */
    @Transactional(rollbackFor = Exception.class)
    public Order create(Integer userId, OrderCreateDTO dto) {
        List<CartItem> cartItems = cartItemMapper.selectByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new BusinessException("购物车为空，无法提交订单");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            totalAmount = totalAmount.add(cartItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setReceiverAddress(dto.getReceiverAddress());
        order.setStatus(0);
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            int rows = productMapper.deductStock(cartItem.getProductId(), cartItem.getQuantity());
            if (rows == 0) {
                throw new BusinessException("商品【" + cartItem.getProductName() + "】库存不足");
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setProductImage(cartItem.getProductImage());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItems.add(orderItem);
        }
        orderItemMapper.batchInsert(orderItems);

        // 下单成功后清空当前用户的购物车
        cartItemMapper.deleteByUserId(userId);

        order.setItems(orderItems);
        return order;
    }

    public List<Order> listByUser(Integer userId) {
        List<Order> orders = orderMapper.selectByUserId(userId);
        orders.forEach(this::fillItems);
        return orders;
    }

    public PageResult<Order> pageAll(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Order> orders = orderMapper.selectAll();
        PageInfo<Order> pageInfo = new PageInfo<>(orders);
        orders.forEach(this::fillItems);
        return PageResult.of(pageInfo);
    }

    public void updateStatus(Integer id, Integer status) {
        if (status == null || status < 0 || status > 4) {
            throw new BusinessException("订单状态不合法");
        }
        int rows = orderMapper.updateStatus(id, status);
        if (rows == 0) {
            throw new BusinessException(404, "订单不存在");
        }
    }

    private void fillItems(Order order) {
        order.setItems(orderItemMapper.selectByOrderId(order.getId()));
    }

    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return time + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
