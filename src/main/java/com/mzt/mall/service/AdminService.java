package com.mzt.mall.service;

import com.mzt.mall.common.BusinessException;
import com.mzt.mall.config.AdminAuthInterceptor;
import com.mzt.mall.dto.AdminLoginDTO;
import com.mzt.mall.entity.AdminUser;
import com.mzt.mall.mapper.AdminUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 后台管理员登录：校验账号密码，生成 token 并保存到 Redis
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    /** 密码加盐：数据库中存储的是 MD5(明文密码 + 盐) */
    private static final String PASSWORD_SALT = "mzt-mall";

    private final AdminUserMapper adminUserMapper;
    private final StringRedisTemplate redisTemplate;

    @Value("${mall.admin.token-expire-hours:2}")
    private long tokenExpireHours;

    public Map<String, Object> login(AdminLoginDTO dto) {
        AdminUser admin = adminUserMapper.selectByUsername(dto.getUsername());
        String encrypted = DigestUtils.md5DigestAsHex((dto.getPassword() + PASSWORD_SALT).getBytes(StandardCharsets.UTF_8));
        if (admin == null || !admin.getPassword().equalsIgnoreCase(encrypted)) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set(AdminAuthInterceptor.TOKEN_KEY_PREFIX + token,
                admin.getId().toString(), Duration.ofHours(tokenExpireHours));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("username", admin.getUsername());
        data.put("nickname", admin.getNickname());
        return data;
    }

    public void logout(String authorization) {
        if (!StringUtils.hasText(authorization)) {
            return;
        }
        String token = authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;
        redisTemplate.delete(AdminAuthInterceptor.TOKEN_KEY_PREFIX + token);
    }
}
