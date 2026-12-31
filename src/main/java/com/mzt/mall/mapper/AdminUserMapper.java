package com.mzt.mall.mapper;

import com.mzt.mall.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AdminUserMapper {

    @Select("select id, username, password, nickname from admin_user where username = #{username}")
    AdminUser selectByUsername(String username);
}
