package com.mzt.mall.mapper;

import com.mzt.mall.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("select id, name, sort from category order by sort asc, id asc")
    List<Category> list();
}
