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
 *
 * 功能说明：
 * 1. 拦截所有 HTTP 请求，检查是否携带有效的 JWT Token
 * 2. 解析 Token 并验证用户身份
 * 3. 支持用户级别密钥验证（实现单点登录互斥）
 * 4. 将认证通过的用戶信息传递到后续业务逻辑
 *
 * 工作流程：
 * ① 从请求头提取 Token → ② 解析用户名 → ③ 查询用户信息 →
 * ④ 使用用户密钥验证 → ⑤ 设置认证属性 → ⑥ 放行请求
 *
 * 安全特性：
 * - 支持 Bearer Token 标准格式
 * - 使用用户级别密钥，防止 Token 被盗用
 * - 用户重新登录后旧 Token 自动失效
 * - 详细的日志记录便于审计
 *
 * @author Fitness Platform Team
 * @version 2.0
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * JWT 工具类
     * 用于生成、解析和验证 JWT Token
     * Spring 依赖注入自动装配
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户数据访问对象
     * 用于从数据库查询用户信息
     * Spring 依赖注入自动装配
     */
    @Autowired
    private UserMapper userMapper;

    /**
     * 核心过滤方法（每次请求自动执行）
     *
     * 执行时机：在 Servlet 处理请求之前被调用
     * 主要职责：
     * 1. 检查请求是否携带有效的 JWT Token
     * 2. 验证 Token 的真实性和有效性
     * 3. 提取用户身份信息并设置到请求上下文中
     * 4. 根据验证结果决定是否放行请求
     *
     * @param request HTTP 请求对象，包含请求头、参数等信息
     * @param response HTTP 响应对象，用于返回错误信息
     * @param chain 过滤器链，用于将请求传递给下一个过滤器或目标 Servlet
     * @throws ServletException Servlet 处理过程中可能抛出的异常
     * @throws IOException IO 操作异常（如读写请求/响应流）
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        // ==================== 第一步：记录日志 ====================
        log.info("=== JWT 过滤器被调用 ===");
        log.info("请求 URL: {}", request.getRequestURI());

        // ==================== 第二步：从请求头获取 Token ====================
        // 标准做法：从 Authorization 请求头中提取 Token
        // 格式要求："Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        String token = getTokenFromRequest(request);
        log.info("Authorization Header: {}", token != null ? "存在" : "null");

        // 如果 Token 不存在，说明是匿名访问，直接放行
        // 注意：具体是否需要强制登录由业务控制器决定
        if (token == null) {
            log.info("Token 为空，直接放行");
            chain.doFilter(request, response);
            return;
        }

        log.info("=== 收到 Token ===");
        log.info("Token 前缀：{}", token.substring(0, Math.min(20, token.length())));

        try {
            // ==================== 第三步：不验证签名，先提取用户名 ====================
            // 为什么先不验证签名？
            // 原因：我们需要先知道是哪个用户，然后使用该用户的密钥进行验证
            // 如果使用全局密钥验证，无法实现"单点登录互斥"功能

            // getUsernameFromTokenWithoutValidation 特点：
            // - 仅解析 JWT payload 部分，不进行签名验证
            // - 即使 Token 被篡改也能提取出用户名（但后续会验证失败）
            // - 性能更好，避免重复解析
            String username = jwtUtil.getUsernameFromTokenWithoutValidation(token);
            log.info("✓ 从 Token 中提取到用户名：{}", username);

            // 用户名不能为空，这是最基本的校验
            if (username == null || username.isEmpty()) {
                log.error("✗ 用户名为空");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"Invalid username\"}");
                return;
            }

            // ==================== 第四步：查询数据库获取用户信息 ====================
            // 根据用户名查询完整的用户对象
            // 包含：userId、jwtSecret、role、status 等关键信息
            UserPO user = userMapper.findByUsername(username);
            log.info("查询用户 {} 的结果：{}", username, user != null ? "找到" : "未找到");

            // 如果数据库中不存在该用户，说明 Token 是伪造的或用户已被删除
            if (user == null) {
                log.error("✗ 用户不存在：{}", username);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"User not found\"}");
                return;
            }

            // ==================== 第五步：使用用户当前的 jwtSecret 验证 Token ====================
            // 核心安全机制：
            // 1. 每个用户有独立的 jwtSecret（存储在数据库）
            // 2. 用户登录时会生成新的 jwtSecret，旧 Token 立即失效
            // 3. 这样可以防止 Token 被盗用或重放攻击

            boolean userValid = false;
            try {
                // validateToken(token, user.getJwtSecret()) 内部逻辑：
                // - 使用用户的 jwtSecret 重新计算签名
                // - 与 Token 中的签名进行比对
                // - 同时检查 Token 是否过期
                userValid = jwtUtil.validateToken(token, user.getJwtSecret());
                log.info("使用用户密钥验证结果：{}", userValid);
            } catch (Exception e) {
                // 捕获可能的异常：
                // - JwtException: Token 格式错误或签名不匹配
                // - IllegalArgumentException: 参数非法
                // - ExpiredJwtException: Token 已过期
                log.error("使用用户密钥验证时抛出异常：{}", e.getMessage(), e);
            }

            // ==================== 第六步：根据验证结果处理请求 ====================
            if (userValid) {
                // ✓ Token 验证成功

                log.info("✓ Token 验证成功，设置认证属性");

                // 将用户信息设置到请求属性中，后续 Controller 可以直接使用
                // 例如：request.getAttribute("username")
                request.setAttribute("username", username);
                request.setAttribute("userId", user.getUserId());
                request.setAttribute("authenticated", true);

                log.info("已设置 authenticated=true, userId={}", user.getUserId());

                // 放行请求，继续执行后续的过滤器链或目标 Servlet
                chain.doFilter(request, response);
            } else {
                // ✗ Token 验证失败

                // 常见失败原因：
                // 1. 用户在别处重新登录（jwtSecret 已更新）
                // 2. Token 已过期
                // 3. Token 被篡改
                log.warn("✗ Token 验证失败：密钥不匹配 - 数据库中的 jwtSecret 与 Token 签名不一致");

                // 返回 401 未授权状态码
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");

                // 返回具体的错误信息（JSON 格式）
                response.getWriter().write("{\"error\": \"Token has been invalidated by new login\"}");
                return;
            }
        } catch (Exception e) {
            // ==================== 第七步：全局异常处理 ====================
            // 捕获所有未处理的异常，防止系统崩溃

            log.error("✗ JWT 验证过程异常：{}", e.getMessage(), e);

            // 返回 401 未授权
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\": \"Invalid token\"}");
        }
    }

    /**
     * 私有工具方法：从 HTTP 请求头中提取 Token
     *
     * 提取规则：
     * 1. 从 "Authorization" 请求头中读取
     * 2. 必须以 "Bearer " 开头（注意有空格）
     * 3. 去掉前缀后返回纯 Token 字符串
     *
     * 示例：
     * 输入："Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     * 输出："eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     *
     * @param request HTTP 请求对象
     * @return 提取到的 Token 字符串；如果不存在或格式不正确则返回 null
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        // 从请求头获取 Authorization 字段值
        String authHeader = request.getHeader("Authorization");

        // 如果头部不存在或为空字符串，返回 null
        if (authHeader == null || authHeader.isEmpty()) {
            return null;
        }

        // 检查是否以 "Bearer " 开头（注意是 7 个字符：B-e-a-r-e-r-空格）
        // 这是 OAuth 2.0 和 JWT 的标准传递格式
        if (authHeader.startsWith("Bearer ")) {
            // 截取第 7 个字符之后的部分作为 Token
            return authHeader.substring(7);
        }

        // 如果格式不正确，也返回 null
        return null;
    }
}
