package com.mzt.mall.mapper;

import com.mzt.mall.entity.Product;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ProductMapper {

    /**
     * 商品分页查询：分页由 PageHelper 拦截 SQL 自动完成
     */
    @Select("<script>" +
            "select id, category_id, name, subtitle, image_url, detail, price, stock, create_time from product " +
            "<where>" +
            "  <if test=\"keyword != null and keyword != ''\"> and name like concat('%', #{keyword}, '%') </if>" +
            "  <if test=\"categoryId != null\"> and category_id = #{categoryId} </if>" +
            "</where>" +
            "order by id desc" +
            "</script>")
    List<Product> selectPage(@Param("keyword") String keyword, @Param("categoryId") Integer categoryId);

    @Select("select id, category_id, name, subtitle, image_url, detail, price, stock, create_time from product where id = #{id}")
    Product selectById(Integer id);

    @Insert("insert into product(category_id, name, subtitle, image_url, detail, price, stock, create_time) " +
            "values(#{categoryId}, #{name}, #{subtitle}, #{imageUrl}, #{detail}, #{price}, #{stock}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("update product set category_id = #{categoryId}, name = #{name}, subtitle = #{subtitle}, " +
            "image_url = #{imageUrl}, detail = #{detail}, price = #{price}, stock = #{stock} where id = #{id}")
    int update(Product product);

    @Delete("delete from product where id = #{id}")
    int deleteById(Integer id);

    /**
     * 扣减库存：stock >= quantity 条件可以防止并发超卖
     */
    @Update("update product set stock = stock - #{quantity} where id = #{id} and stock >= #{quantity}")
    int deductStock(@Param("id") Integer id, @Param("quantity") Integer quantity);
}
