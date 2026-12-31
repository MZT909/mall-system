package com.mzt.mall.mapper;

import com.mzt.mall.entity.CartItem;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CartItemMapper {

    /**
     * 查询购物车列表：关联商品表带出商品名称、图片、价格和库存
     */
    @Select("select c.id, c.user_id, c.product_id, c.quantity, c.create_time, " +
            "p.name as product_name, p.image_url as product_image, p.price, p.stock " +
            "from cart_item c join product p on c.product_id = p.id " +
            "where c.user_id = #{userId} order by c.id desc")
    List<CartItem> selectByUserId(Integer userId);

    @Select("select id, user_id, product_id, quantity, create_time from cart_item " +
            "where user_id = #{userId} and product_id = #{productId} limit 1")
    CartItem selectByUserAndProduct(@Param("userId") Integer userId, @Param("productId") Integer productId);

    @Insert("insert into cart_item(user_id, product_id, quantity, create_time) " +
            "values(#{userId}, #{productId}, #{quantity}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CartItem item);

    @Update("update cart_item set quantity = #{quantity} where id = #{id} and user_id = #{userId}")
    int updateQuantity(@Param("id") Integer id, @Param("userId") Integer userId, @Param("quantity") Integer quantity);

    @Delete("delete from cart_item where id = #{id} and user_id = #{userId}")
    int deleteById(@Param("id") Integer id, @Param("userId") Integer userId);

    @Delete("delete from cart_item where user_id = #{userId}")
    int deleteByUserId(Integer userId);
}
