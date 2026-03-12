package com.lisi.fitness.fitness_platform2.util;

import com.lisi.fitness.fitness_platform2.constant.enums.RoleEnum;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * 权限验证工具类
 */
@Slf4j
@Component
public class AuthUtil {

    @Autowired
    private UserService userService;

    /**
     * 验证用户是否已登录
     * @param request HTTP 请求
     * @return 已登录返回 true，否则返回 false
     */
    public boolean isAuthenticated(HttpServletRequest request) {
        Boolean authenticated = (Boolean) request.getAttribute("authenticated");
        return authenticated != null && authenticated;
    }

    /**
     * 获取当前登录用户的 ID
     * @param request HTTP 请求
     * @return 用户 ID，未登录返回 null
     */
    public Long getCurrentUserId(HttpServletRequest request) {
        return (Long) request.getAttribute("userId");
    }

    /**
     * 获取当前登录用户的信息
     * @param request HTTP 请求
     * @return 用户对象，未登录返回 null
     */
    public UserPO getCurrentUser(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return null;
        }
        try {
            return userService.getUserById(userId);
        } catch (Exception e) {
            log.error("获取当前用户信息失败", e);
            return null;
        }
    }

    /**
     * 验证当前用户是否为管理员
     * @param request HTTP 请求
     * @return 是管理员返回 true，否则返回 false
     */
    public boolean isAdmin(HttpServletRequest request) {
        UserPO user = getCurrentUser(request);
        if (user == null) {
            return false;
        }
        return RoleEnum.ADMIN.equals(user.getRole());
    }

    /**
     * 验证管理员权限，如果不是管理员则返回错误信息
     * @param request HTTP 请求
     * @return 验证通过返回 null，否则返回错误消息
     */
    public String validateAdminPermission(HttpServletRequest request) {
        log.info("=== 开始验证管理员权限 ===");

        Boolean authenticated = (Boolean) request.getAttribute("authenticated");
        log.info("authenticated 属性：{}", authenticated);

        if (!isAuthenticated(request)) {
            log.warn("用户未认证");
            return "未认证，请先登录";
        }

        Long userId = getCurrentUserId(request);
        log.info("当前用户 ID: {}", userId);

        if (userId == null) {
            log.warn("无法获取当前用户 ID");
            return "无法获取当前用户 ID";
        }

        UserPO user = getCurrentUser(request);
        log.info("当前用户信息：username={}, role={}", user != null ? user.getUsername() : "null", user != null ? user.getRole() : "null");

        if (user == null) {
            log.warn("当前用户不存在");
            return "当前用户不存在";
        }

        if (user.getRole() != RoleEnum.ADMIN) {
            log.warn("用户 {} 不是管理员角色", user.getUsername());
            return "权限不足，只有管理员才能执行此操作";
        }

        log.info("管理员权限验证通过");
        return null;
    }
}
