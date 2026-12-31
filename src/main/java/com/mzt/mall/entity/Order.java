package com.mzt.mall.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Order {
    private Integer id;
    private String orderNo;
    private Integer userId;
    private BigDecimal totalAmount;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    /** 0 待支付 1 已支付 2 已发货 3 已完成 4 已取消 */
    private Integer status;
    private LocalDateTime createTime;

    /** 订单明细，非数据库字段 */
    private List<OrderItem> items;
}
