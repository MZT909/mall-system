package com.mzt.mall.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {
    private Integer id;
    private Integer categoryId;
    private String name;
    private String subtitle;
    private String imageUrl;
    private String detail;
    private BigDecimal price;
    private Integer stock;
    private LocalDateTime createTime;
}
