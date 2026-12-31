package com.mzt.mall.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CartItem {
    private Integer id;
    private Integer userId;
    private Integer productId;
    private Integer quantity;
    private LocalDateTime createTime;

    /** 以下字段来自商品表关联查询，用于购物车列表展示 */
    private String productName;
    private String productImage;
    private BigDecimal price;
    private Integer stock;

    /** 小计金额 */
    public BigDecimal getSubtotal() {
        if (price == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
