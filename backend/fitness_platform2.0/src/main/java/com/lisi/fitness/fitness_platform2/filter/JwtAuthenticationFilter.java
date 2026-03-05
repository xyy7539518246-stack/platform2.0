package com.lisi.fitness.fitness_platform2.filter;

import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.mapper.UserMapper;
import com.lisi.fitness.fitness_platform2.util.JwtUtil;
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

        // 从请求头中获取 Authorization 字段
        String authHeader = request.getHeader("Authorization");

        // 如果请求头为空或不以"Bearer "开头，直接放行
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 提取 JWT 令牌（去掉"Bearer "前缀）
        String token = authHeader.substring(7);

        // 验证令牌
        if (jwtUtil.validateToken(token)) {
            // 令牌有效，设置用户信息到请求上下文
            String username = jwtUtil.getUsernameFromToken(token);
            UserPO user = userMapper.findByUsername(username);
            if (user != null) {
                request.setAttribute("username", username);
                request.setAttribute("userId", user.getUserId());
                request.setAttribute("authenticated", true);
            }
            // 继续执行后续过滤器
            filterChain.doFilter(request, response);
        } else {
            // 令牌无效，返回 401
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\": \"Invalid or expired token\"}");
        }
    }

}
