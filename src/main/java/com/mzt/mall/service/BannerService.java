package com.mzt.mall.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mzt.mall.entity.Banner;
import com.mzt.mall.mapper.BannerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;

/**
 * 首页轮播：使用 Redis 缓存轮播列表，减少数据库访问
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BannerService {

    private static final String BANNER_CACHE_KEY = "mall:banner:list";

    private final BannerMapper bannerMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public List<Banner> list() {
        // 1. 先查 Redis 缓存
        String json = redisTemplate.opsForValue().get(BANNER_CACHE_KEY);
        if (StringUtils.hasText(json)) {
            try {
                return objectMapper.readValue(json, new TypeReference<List<Banner>>() {
                });
            } catch (Exception e) {
                log.warn("轮播缓存反序列化失败：{}", e.getMessage());
            }
        }
        // 2. 缓存未命中，查询数据库
        List<Banner> banners = bannerMapper.list();
        // 3. 写回 Redis，过期时间 10 分钟
        try {
            redisTemplate.opsForValue().set(BANNER_CACHE_KEY, objectMapper.writeValueAsString(banners), Duration.ofMinutes(10));
        } catch (Exception e) {
            log.warn("轮播缓存写入失败：{}", e.getMessage());
        }
        return banners;
    }
}
