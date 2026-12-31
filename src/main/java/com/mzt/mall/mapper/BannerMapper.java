package com.mzt.mall.mapper;

import com.mzt.mall.entity.Banner;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BannerMapper {

    @Select("select id, title, image_url, sort from banner order by sort asc, id asc")
    List<Banner> list();
}
