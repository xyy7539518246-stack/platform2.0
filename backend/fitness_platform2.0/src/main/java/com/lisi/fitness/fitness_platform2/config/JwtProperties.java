package com.lisi.fitness.fitness_platform2.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * JWT 密钥
     */
    private String secretKey;

    /**
     * JWT 有效期（毫秒）
     */
    private long validityInMilliseconds;
}