package com.lisi.fitness.fitness_platform2.filter;

import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.mapper.UserMapper;
import com.lisi.fitness.fitness_platform2.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 认证过滤器
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        log.info("=== JWT 过滤器被调用 ===");
        log.info("请求 URL: {}", request.getRequestURI());

        // 从请求头中获取 Authorization 字段
        String authHeader = request.getHeader("Authorization");

        // 如果请求头为空或不以"Bearer "开头，直接放行
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 提取 JWT 令牌（去掉"Bearer "前缀）
        String token = authHeader.substring(7);
        log.info("=== 收到 Token ===");
        log.info("Token 前缀：{}", token.substring(0, Math.min(20, token.length())));
        // 先用全局密钥验证（这步应该会失败）
        String username = null;
        try {
            username = jwtUtil.getUsernameFromToken(token);
            log.info("从 Token 中提取到用户名：{}", username);
        } catch (Exception e) {
            log.info("使用全局密钥解析失败，尝试不验证签名的方式...");
            try {
                username = jwtUtil.getUsernameFromTokenWithoutValidation(token);
                log.info("不验证签名解析到用户名：{}", username);
            } catch (Exception e2) {
                log.error("无法从 Token 中提取用户名：{}", e2.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"Invalid token format\"}");
                return;
            }
        }
        UserPO user = userMapper.findByUsername(username);
        if (user == null) {
            log.error("用户不存在：{}", username);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\": \"User not found\"}");
            return;
        }
        log.info("用户 {} 的 jwtSecret: {}", username,
                user.getJwtSecret() != null ? user.getJwtSecret().substring(0, Math.min(8, user.getJwtSecret().length())) : "null");
        // 使用用户当前的 jwtSecret 验证 token
        boolean userValid = false;
        try {
            userValid = jwtUtil.validateToken(token, user.getJwtSecret());
            log.info("使用用户密钥验证结果：{}", userValid);
        } catch (Exception e) {
            log.error("使用用户密钥验证时抛出异常：{}", e.getMessage(), e);
        }
        if (userValid) {
            log.info("Token 验证成功");
            request.setAttribute("username", username);
            request.setAttribute("userId", user.getUserId());
            request.setAttribute("authenticated", true);
            // 继续执行后续过滤器
            filterChain.doFilter(request, response);
        } else {
            // token 已失效（用户在别处重新登录）
            log.warn("Token 验证失败：密钥不匹配 - 数据库中的 jwtSecret 与 Token 签名不一致");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\": \"Token has been invalidated by new login\"}");
            return;
        }
    }

}
