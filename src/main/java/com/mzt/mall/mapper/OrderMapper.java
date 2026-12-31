package com.mzt.mall.mapper;

import com.mzt.mall.entity.Order;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OrderMapper {

    @Insert("insert into orders(order_no, user_id, total_amount, receiver_name, receiver_phone, receiver_address, status, create_time) " +
            "values(#{orderNo}, #{userId}, #{totalAmount}, #{receiverName}, #{receiverPhone}, #{receiverAddress}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    @Select("select id, order_no, user_id, total_amount, receiver_name, receiver_phone, receiver_address, status, create_time " +
            "from orders where user_id = #{userId} order by id desc")
    List<Order> selectByUserId(Integer userId);

    @Select("select id, order_no, user_id, total_amount, receiver_name, receiver_phone, receiver_address, status, create_time " +
            "from orders order by id desc")
    List<Order> selectAll();

    @Update("update orders set status = #{status} where id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);
}
