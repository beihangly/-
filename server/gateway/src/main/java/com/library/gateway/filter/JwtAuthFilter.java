package com.library.gateway.filter;

import com.library.common.constant.SystemConstants;
import com.library.common.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * JWT 全局鉴权过滤器
 */
@Slf4j
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    /** 白名单路径（GET公开，写操作需登录） */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/api/auth/login",
            "/api/auth/register",
            "/api/notices"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String method = request.getMethodValue();

        // 白名单放行（公告只放行GET，写操作需登录）
        if (isWhiteListed(path, method)) {
            return chain.filter(exchange);
        }

        // 获取 Token
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith(SystemConstants.TOKEN_PREFIX)) {
            return unauthorized(exchange, "未提供认证信息");
        }

        String token = authHeader.substring(SystemConstants.TOKEN_PREFIX.length());

        // 校验 JWT
        if (JwtUtils.isExpired(token)) {
            return unauthorized(exchange, "Token已过期");
        }

        Long userId = JwtUtils.getUserId(token);
        String username = JwtUtils.getUsername(token);
        String role = JwtUtils.getRole(token);

        if (userId == null) {
            return unauthorized(exchange, "无效的Token");
        }

        // 检查 Redis 中是否有该 token（防止退出后继续使用）
        try {
            String redisToken = redisTemplate.opsForValue().get("token:" + userId);
            if (redisToken != null && !redisToken.equals(token)) {
                return unauthorized(exchange, "Token已失效");
            }
        } catch (Exception e) {
            // Redis 不可用时跳过校验
        }

        // 透传用户信息给下游服务
        ServerHttpRequest newRequest = request.mutate()
                .header(SystemConstants.HEADER_USER_ID, String.valueOf(userId))
                .header(SystemConstants.HEADER_USERNAME, username)
                .header(SystemConstants.HEADER_USER_ROLE, role)
                .build();

        return chain.filter(exchange.mutate().request(newRequest).build());
    }

    private boolean isWhiteListed(String path, String method) {
        // 公告的GET请求公开，写操作需要登录
        if (path.startsWith("/api/notices") && "GET".equalsIgnoreCase(method)) return true;
        return WHITE_LIST.stream().filter(p -> !p.equals("/api/notices")).anyMatch(path::startsWith);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":401,\"message\":\"" + message + "\",\"data\":null,\"timestamp\":" + System.currentTimeMillis() + "}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
