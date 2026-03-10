package com.lisi.fitness.fitness_platform2.config;

import com.lisi.fitness.fitness_platform2.util.JwtUtil;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 认证拦截器
 * 用于拦截所有需要认证的 HTTP 请求，验证 JWT Token 的有效性
 * 工作流程：
 * 1. 从请求头中提取 Authorization 字段
 * 2. 验证字段格式是否为 "Bearer {token}"
 * 3. 解析 Token 并获取用户名
 * 4. 将用户名设置到请求属性中，供后续业务使用
 *
 * @author Fitness Platform Team
 * @version 1.0
 */
public class JwtInterceptor implements HandlerInterceptor {

    /**
     * JWT 工具类实例（通过构造函数注入）
     * 用于解析和验证 JWT Token
     */
    private final JwtUtil jwtUtil;

    /**
     * 构造函数注入 JwtUtil
     * Spring 会自动传入配置好的 JwtUtil Bean
     *
     * @param jwtUtil JWT 工具类实例
     */
    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * 预处理方法 - 在控制器方法执行前调用
     * 主要功能：验证 JWT Token 的有效性
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param handler 被拦截的处理程序对象
     * @return true - 验证通过，继续执行后续处理
     *         false - 验证失败，中断请求处理
     * @throws Exception 可能的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头中获取 Authorization 字段
        String authHeader = request.getHeader("Authorization");

        // 检查 Authorization 是否为空或格式不正确
        // 正确的格式应该是："Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(401); // 设置 HTTP 状态码：未授权
            response.getWriter().write("未登录，请先登录"); // 返回错误信息
            return false; // 中断请求，不调用控制器
        }

        // 提取 Token（去掉"Bearer "前缀，共 7 个字符）
        String token = authHeader.substring(7);

        try {
            // 使用 JwtUtil 解析 Token，获取用户名
            // getUsernameFromToken() 方法会：
            // 1. 验证 Token 签名是否有效
            // 2. 检查 Token 是否过期
            // 3. 从 payload 中提取用户名（subject）
            String username = jwtUtil.getUsernameFromToken(token);

            // 将用户名设置到请求属性中，方便后续业务逻辑使用
            // 例如：可以通过 request.getAttribute("username") 获取
            request.setAttribute("username", username);

            return true; // 验证通过，继续执行后续处理（调用控制器）
        } catch (Exception e) {
            // Token 无效或已过期
            response.setStatus(401); // 设置 HTTP 状态码：未授权
            response.getWriter().write("token 无效或已过期"); // 返回错误信息
            return false; // 中断请求
        }
    }
}

