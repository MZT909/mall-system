package com.mzt.mall.entity;

import lombok.Data;

@Data
public class AdminUser {
    private Integer id;
    private String username;
    private String password;
    private String nickname;
}
