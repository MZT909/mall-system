package com.mzt.mall.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mzt.mall.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 后台登录校验拦截器：校验请求头中的 token 是否存在于 Redis
 */
@Component
@RequiredArgsConstructor
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String TOKEN_KEY_PREFIX = "mall:admin:token:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 浏览器跨域预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        boolean loggedIn = StringUtils.hasText(token)
                && Boolean.TRUE.equals(redisTemplate.hasKey(TOKEN_KEY_PREFIX + token));

        if (!loggedIn) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getOutputStream().write(
                    objectMapper.writeValueAsString(Result.error(401, "未登录或登录已过期"))
                            .getBytes(StandardCharsets.UTF_8));
            return false;
        }
        return true;
    }
}
