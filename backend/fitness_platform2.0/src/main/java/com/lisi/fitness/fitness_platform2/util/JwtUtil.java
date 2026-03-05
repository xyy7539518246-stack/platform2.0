package com.lisi.fitness.fitness_platform2.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.lisi.fitness.fitness_platform2.config.JwtProperties;
import javax.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;

/**
 * JWT 工具类
 */

@Component
public class JwtUtil {

    @Autowired
    private JwtProperties jwtProperties;

    private Key key;

    @PostConstruct
    protected void init() {
        this.key = Keys.hmacShaKeyFor(jwtProperties.getSecretKey().getBytes());
    }


    /**
     * 创建 JWT 令牌（使用用户级别密钥）
     * @param username 用户名
     * @param userJwtSecret 用户级别的 JWT 密钥
     * @return JWT 令牌字符串
     */
    public String createToken(String username, String userJwtSecret) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + getValidityInMilliseconds());

        // 如果提供了用户级别的密钥，使用用户密钥；否则使用全局密钥
        Key signingKey = (userJwtSecret != null && !userJwtSecret.isEmpty())
                ? Keys.hmacShaKeyFor(userJwtSecret.getBytes())
                : key;

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 创建 JWT 令牌（使用全局密钥）
     * @param username 用户名
     * @return JWT 令牌字符串
     */
    public String createToken(String username) {
        return createToken(username, null);
    }

    /**
     * 验证令牌是否有效（支持用户级别密钥）
     * @param token JWT 令牌
     * @param userJwtSecret 用户当前的 JWT 密钥
     * @return 是否有效
     */
    public boolean validateToken(String token, String userJwtSecret) {
        try {
            // 如果提供了用户级别的密钥，使用该密钥验证；否则使用全局密钥
            Key signingKey = (userJwtSecret != null && !userJwtSecret.isEmpty())
                    ? Keys.hmacShaKeyFor(userJwtSecret.getBytes())
                    : key;

            Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 验证令牌是否有效（使用全局密钥）
     * @param token JWT 令牌
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        return validateToken(token, null);
    }

    /**
     * 从令牌中获取用户名
     * @param token JWT 令牌
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        return getUsernameFromToken(token, null);
    }
    /**
     * 从令牌中获取用户名（支持用户级别密钥）
     * @param token JWT 令牌
     * @param userJwtSecret 用户当前的 JWT 密钥
     * @return 用户名
     */
    public String getUsernameFromToken(String token, String userJwtSecret) {
        // 如果提供了用户级别的密钥，使用该密钥验证；否则使用全局密钥
        Key signingKey = (userJwtSecret != null && !userJwtSecret.isEmpty())
                ? Keys.hmacShaKeyFor(userJwtSecret.getBytes())
                : key;

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }
    /**
     * 获取令牌过期时间
     * @param token JWT 令牌
     * @return 过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        return getExpirationDateFromToken(token, null);
    }
    /**
     * 获取令牌过期时间（支持用户级别密钥）
     * @param token JWT 令牌
     * @param userJwtSecret 用户当前的 JWT 密钥
     * @return 过期时间
     */
    public Date getExpirationDateFromToken(String token, String userJwtSecret) {
        // 如果提供了用户级别的密钥，使用该密钥验证；否则使用全局密钥
        Key signingKey = (userJwtSecret != null && !userJwtSecret.isEmpty())
                ? Keys.hmacShaKeyFor(userJwtSecret.getBytes())
                : key;

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getExpiration();
    }
    /**
     * 获取令牌签发时间（使用全局密钥）
     * @param token JWT 令牌
     * @return 签发时间
     */
    public Date getIssuedAtFromToken(String token) {
        return getIssuedAtFromToken(token, null);
    }
    /**
     * 获取令牌签发时间（支持用户级别密钥）
     * @param token JWT 令牌
     * @param userJwtSecret 用户当前的 JWT 密钥
     * @return 签发时间
     */
    public Date getIssuedAtFromToken(String token, String userJwtSecret) {
        // 如果提供了用户级别的密钥，使用该密钥验证；否则使用全局密钥
        Key signingKey = (userJwtSecret != null && !userJwtSecret.isEmpty())
                ? Keys.hmacShaKeyFor(userJwtSecret.getBytes())
                : key;

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getIssuedAt();
    }
    /**
     * 获取令牌有效期（毫秒）
     * @return 有效期毫秒数
     */
    public long getValidityInMilliseconds() {
        return jwtProperties.getValidityInMilliseconds();
    }
    /**
     * 从令牌中获取用户名（不验证签名，仅用于获取用户名）
     * @param token JWT 令牌
     * @return 用户名
     */
    public String getUsernameFromTokenWithoutValidation(String token) {
        try {
            // 手动解析 JWT 的 payload 部分（不验证签名）
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new JwtException("Invalid JWT format: " + token);
            }

            // 解码 payload 部分（JWT 使用 Base64Url 编码）
            String payload = parts[1];
            byte[] decoded = java.util.Base64.getUrlDecoder().decode(payload);
            String json = new String(decoded, java.nio.charset.StandardCharsets.UTF_8);

            // 简单解析 JSON 获取 subject (用户名)
            com.fasterxml.jackson.databind.JsonNode node =
                    new com.fasterxml.jackson.databind.ObjectMapper().readTree(json);
            String username = node.get("sub").asText();

            return username;
        } catch (Exception e) {
            throw new JwtException("Failed to parse JWT: " + e.getMessage());
        }
    }

}
