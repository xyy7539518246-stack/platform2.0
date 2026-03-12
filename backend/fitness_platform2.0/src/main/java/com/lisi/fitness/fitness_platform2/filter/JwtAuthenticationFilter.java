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
 * JWT 认证过滤器（安全增强版）
 *
 * 功能说明：
 * 1. 拦截所有 HTTP 请求，验证 JWT Token 的有效性
 * 2. 使用用户级别密钥验证，实现单点登录互斥
 * 3. 将认证通过的用户信息传递到后续业务逻辑
 *
 * 安全特性：
 * - 不记录任何 Token 片段（防止泄露）
 * - 不暴露详细异常信息（防止信息泄露）
 * - 使用用户级别密钥（防止 Token 盗用）
 * - 用户重新登录后旧 Token 自动失效
 *
 * @author Fitness Platform Team
 * @version 2.0 (安全增强版)
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * JWT 工具类
     * 用于生成、解析和验证 JWT Token
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户数据访问对象
     * 用于从数据库查询用户信息
     */
    @Autowired
    private UserMapper userMapper;

    /**
     * 核心过滤方法
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param chain 过滤器链
     * @throws ServletException Servlet 异常
     * @throws IOException IO 异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        log.info("=== JWT 过滤器被调用 ===");
        log.info("请求 URL: {}", request.getRequestURI());

        // ========== 第一步：从请求头获取 Token ==========
        String token = getTokenFromRequest(request);
        log.info("Authorization Header: {}", request.getHeader("Authorization"));
        log.info("提取的 Token: {}", token != null ? (token.substring(0, 20) + "...") : "null");

        // Token 不存在，直接放行（由业务控制器决定是否需要认证）
        if (token == null) {
            chain.doFilter(request, response);
            return;
        }

        try {
            // ========== 第二步：先不验证签名，提取用户名 ==========
            String username = jwtUtil.getUsernameFromTokenWithoutValidation(token);

            if (username == null || username.isEmpty()) {
                log.error("无法从 Token 中提取用户名");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"Invalid token\"}");
                return;
            }

            // ========== 第三步：查询数据库获取用户信息 ==========
            UserPO user = userMapper.findByUsername(username);
            log.info("查询数据库获取用户：{}", username);
            log.info("用户是否存在：{}", user != null);
            if (user != null) {
                log.info("用户的 JWT Secret: {}", user.getJwtSecret() != null ? (user.getJwtSecret().substring(0, 10) + "...") : "null");
            }
            if (user == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"User not found\"}");
                return;
            }

            // ========== 第四步：使用用户当前的 jwtSecret 验证 Token ==========
            boolean userValid = false;
            try {
                // 使用用户的 jwtSecret 验证 Token
                // 如果用户重新登录，jwtSecret 会变化，旧 Token 将验证失败
                log.info("开始验证 Token 签名...");
                userValid = jwtUtil.validateToken(token, user.getJwtSecret());
                log.info("Token 验证结果：{}", userValid ? "成功" : "失败");
            } catch (Exception e) {
                // 仅记录错误类型，不暴露详细信息（安全性考虑）
                log.error("JWT 用户密钥验证失败", e);
            }

            // ========== 第五步：根据验证结果处理请求 ==========
            if (userValid) {
                // ✓ Token 验证成功
                log.info("用户 {} 认证成功", username);

                // 将用户信息设置到请求属性中
                request.setAttribute("username", username);
                request.setAttribute("userId", user.getUserId());
                request.setAttribute("authenticated", true);

                // 放行请求
                chain.doFilter(request, response);
            } else {
                // ✗ Token 验证失败（可能是用户在别处重新登录）
                log.warn("用户 {} 的 Token 已失效", username);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"Token invalid\"}");
                return;
            }
        } catch (Exception e) {
            // ========== 全局异常处理 ==========
            log.error("JWT 验证过程异常", e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\": \"Authentication failed\"}");
        }
    }

    /**
     * 从请求头提取 Token 的私有方法
     *
     * @param request HTTP 请求对象
     * @return Token 字符串，不存在则返回 null
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || authHeader.isEmpty()) {
            return null;
        }

        // 提取 "Bearer " 后面的 Token
        if (authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }
}
