package com.mzt.mall.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.mzt.mall.common.BusinessException;
import com.mzt.mall.common.PageResult;
import com.mzt.mall.dto.ProductSaveDTO;
import com.mzt.mall.entity.Product;
import com.mzt.mall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品服务：列表分页检索 + 商品详情缓存
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private static final String PRODUCT_CACHE_PREFIX = "mall:product:detail:";
    private static final Duration PRODUCT_CACHE_TTL = Duration.ofMinutes(30);

    private final ProductMapper productMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 商品分页列表：PageHelper.startPage 后的第一条 SQL 会被自动加上 limit
     */
    public PageResult<Product> page(String keyword, Integer categoryId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.selectPage(keyword, categoryId);
        return PageResult.of(new PageInfo<>(list));
    }

    /**
     * 商品详情：先查 Redis 缓存，未命中再查数据库并写回缓存
     */
    public Product getDetail(Integer id) {
        String cacheKey = PRODUCT_CACHE_PREFIX + id;
        String json = redisTemplate.opsForValue().get(cacheKey);
        if (StringUtils.hasText(json)) {
            try {
                return objectMapper.readValue(json, Product.class);
            } catch (Exception e) {
                log.warn("商品缓存反序列化失败：{}", e.getMessage());
            }
        }

        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        try {
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(product), PRODUCT_CACHE_TTL);
        } catch (Exception e) {
            log.warn("商品缓存写入失败：{}", e.getMessage());
        }
        return product;
    }

    public Product create(ProductSaveDTO dto) {
        Product product = toEntity(dto);
        product.setCreateTime(LocalDateTime.now());
        productMapper.insert(product);
        return product;
    }

    public Product update(Integer id, ProductSaveDTO dto) {
        Product old = productMapper.selectById(id);
        if (old == null) {
            throw new BusinessException(404, "商品不存在");
        }
        Product product = toEntity(dto);
        product.setId(id);
        productMapper.update(product);
        // 修改商品后删除详情缓存，下次查询会重新加载最新数据
        redisTemplate.delete(PRODUCT_CACHE_PREFIX + id);
        return productMapper.selectById(id);
    }

    public void delete(Integer id) {
        if (productMapper.selectById(id) == null) {
            throw new BusinessException(404, "商品不存在");
        }
        productMapper.deleteById(id);
        redisTemplate.delete(PRODUCT_CACHE_PREFIX + id);
    }

    private Product toEntity(ProductSaveDTO dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setSubtitle(dto.getSubtitle());
        product.setCategoryId(dto.getCategoryId());
        product.setImageUrl(dto.getImageUrl());
        product.setDetail(dto.getDetail());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        return product;
    }
}
