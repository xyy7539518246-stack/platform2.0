package com.lisi.fitness.fitness_platform2.config;

import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.mapper.UserMapper;
import com.lisi.fitness.fitness_platform2.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 认证拦截器（已修复安全漏洞）
 *
 * 功能说明：
 * 1. 拦截所有需要认证的 HTTP 请求，验证 JWT Token 的有效性
 * 2. 使用用户级别密钥进行验证，实现单点登录互斥
 * 3. 将认证通过的用户信息传递到后续业务逻辑
 *
 * 安全特性：
 * - 支持 Bearer Token 标准格式
 * - 使用用户级别密钥验证（防止 Token 被盗用）
 * - 用户重新登录后旧 Token 自动失效
 * - 详细的日志记录便于审计
 *
 * 工作流程：
 * ① 从请求头提取 Token → ② 解析用户名 → ③ 查询用户信息 →
 * ④ 使用用户密钥验证 → ⑤ 设置用户 ID → ⑥ 放行请求
 *
 * @author Fitness Platform Team
 * @version 2.0 (已修复安全漏洞)
 */
@Slf4j
public class JwtInterceptor implements HandlerInterceptor {

    /**
     * JWT 工具类（通过构造函数注入）
     * 用于解析和验证 JWT Token
     */
    private final JwtUtil jwtUtil;

    /**
     * 用户数据访问对象（通过构造函数注入）
     * 用于从数据库查询用户信息
     */
    private final UserMapper userMapper;

    /**
     * 构造函数注入依赖
     * Spring 会自动传入配置好的 Bean 实例
     *
     * @param jwtUtil JWT 工具类
     * @param userMapper 用户 Mapper
     */
    public JwtInterceptor(JwtUtil jwtUtil, UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
    }

    /**
     * 预处理方法 - 在控制器方法执行前调用
     *
     * 主要功能：
     * 1. 验证 JWT Token 的真实性和有效性
     * 2. 使用用户级别密钥进行验证（实现单点登录互斥）
     * 3. 将用户 ID 设置到请求属性中供后续使用
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param handler 被拦截的处理程序对象
     * @return true - 验证通过，继续执行后续处理
     *         false- 验证失败，中断请求处理
     * @throws Exception 可能的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头中获取 Authorization 字段
        String authHeader = request.getHeader("Authorization");

        // 检查 Authorization 是否为空或格式不正确
        // 正确的格式应该是："Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("⚠️ Authorization header 为空或格式不正确");
            response.setStatus(401); // 设置 HTTP 状态码：未授权
            response.getWriter().write("未登录，请先登录"); // 返回错误信息
            return false; // 中断请求，不调用控制器
        }

        // 提取 Token（去掉"Bearer "前缀，共 7 个字符）
        String token = authHeader.substring(7);
        log.info("=== 收到 Token ===");
        log.info("Token 前缀：{}", token.substring(0, Math.min(20, token.length())));

        try {
            // ==================== 第一步：先不验证签名，提取用户名 ====================
            // 为什么先不验证签名？
            // 原因：我们需要先知道是哪个用户，然后使用该用户的密钥进行验证
            // 如果使用全局密钥验证，无法实现"单点登录互斥"功能

            // getUsernameFromTokenWithoutValidation 特点：
            // - 仅解析 JWT payload 部分，不进行签名验证
            // - 即使 Token 被篡改也能提取出用户名（但后续会验证失败）
            String username = jwtUtil.getUsernameFromTokenWithoutValidation(token);
            log.info("✓ 从 Token 中提取到用户名：{}", username);

            // 用户名不能为空，这是最基本的校验
            if (username == null || username.isEmpty()) {
                log.error("✗ 用户名为空");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"Invalid username\"}");
                return false;
            }

            // ==================== 第二步：查询数据库获取用户信息 ====================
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
                return false;
            }

            // ==================== 第三步：使用用户当前的 jwtSecret 验证 Token ====================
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

            // ==================== 第四步：根据验证结果处理请求 ====================
            if (userValid) {
                // ✓ Token 验证成功
                log.info("✓ Token 验证成功，设置用户 ID");

                // 将用户 ID 设置到请求属性中，方便后续业务逻辑使用
                // 例如：可以通过 request.getAttribute("currentUserId") 获取
                request.setAttribute("currentUserId", user.getUserId());
                request.setAttribute("username", username);
                request.setAttribute("authenticated", true);

                log.info("已设置 authenticated=true, userId={}", user.getUserId());

                // 验证通过，继续执行后续处理（调用控制器）
                return true;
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
                return false;
            }
        } catch (Exception e) {
            // ==================== 第五步：全局异常处理 ====================
            // 捕获所有未处理的异常，防止系统崩溃

            log.error("✗ JWT 验证过程异常：{}", e.getMessage(), e);
            response.setStatus(401); // 设置 HTTP 状态码：未授权
            response.getWriter().write("token 无效或已过期"); // 返回错误信息
            return false; // 中断请求
        }
    }
}


