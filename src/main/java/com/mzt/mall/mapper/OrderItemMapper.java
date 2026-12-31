package com.mzt.mall.mapper;

import com.mzt.mall.entity.OrderItem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderItemMapper {

    @Insert("<script>" +
            "insert into order_item(order_id, product_id, product_name, product_image, price, quantity) values " +
            "<foreach collection='items' item='item' separator=','>" +
            "(#{item.orderId}, #{item.productId}, #{item.productName}, #{item.productImage}, #{item.price}, #{item.quantity})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("items") List<OrderItem> items);

    @Select("select id, order_id, product_id, product_name, product_image, price, quantity from order_item where order_id = #{orderId}")
    List<OrderItem> selectByOrderId(Integer orderId);
}
