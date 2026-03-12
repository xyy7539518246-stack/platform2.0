package com.lisi.fitness.fitness_platform2.config;
import com.lisi.fitness.fitness_platform2.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 创建Web配置类注册过滤器
 */
@Configuration
public class WebConfig {
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 注册 JWT 过滤器
     * 配置需要拦截的路径和排除的路径
     */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration() {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>();

        // 设置过滤器
        registration.setFilter(jwtAuthenticationFilter);

        // 设置拦截路径（所有 API 请求）
        registration.addUrlPatterns(
                "/api/*","/user/info/*",
                "/user/update",
                "/user/reset-password",
                "/user/token/refresh",
                "/fitnessplan/*",
                "/admin/*",
                "/diet-plan/*",
                "/exercise-action/*"
        );

        // 设置优先级（数字越小优先级越高）
        registration.setOrder(1);

        // 设置过滤器名称
        registration.setName("jwtAuthenticationFilter");

        return registration;
    }
}
