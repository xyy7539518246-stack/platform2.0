package com.lisi.fitness.fitness_platform2.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lisi.fitness.fitness_platform2.constant.enums.RoleEnum;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.AdminAddRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.request.UserPageRequest;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.UserLoginResponse;
import com.lisi.fitness.fitness_platform2.entity.DTO.response.UserPageResponse;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.service.UserService;
import com.lisi.fitness.fitness_platform2.util.AuthUtil;
import com.lisi.fitness.fitness_platform2.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 管理员控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthUtil authUtil;

    /**
     * 管理员添加其他管理员
     */
    @PostMapping("/add")
    public Result<Boolean> addAdmin(HttpServletRequest request, @RequestBody @Validated AdminAddRequest requestDTO) {
        log.info("=== 收到管理员添加请求 ===");
        log.info("adminUsername: {}", requestDTO.getUsername());
        log.info("adminPhone: {}", UserLoginResponse.maskPhone(requestDTO.getPhone()));

        String errorMessage = authUtil.validateAdminPermission(request);
        if (errorMessage != null) {
            return Result.fail(errorMessage);
        }

        if (!requestDTO.getPassword().equals(requestDTO.getConfirmPassword())) {
            return Result.fail("两次输入的密码不一致");
        }

        UserPO admin = new UserPO();
        BeanUtils.copyProperties(requestDTO, admin);

        boolean success = userService.addAdmin(admin);

        if (success) {
            log.info("管理员 {} 成功添加新管理员 {}", authUtil.getCurrentUserId(request), requestDTO.getUsername());
            return Result.success(true);
        } else {
            log.error("管理员 {} 添加新管理员失败", authUtil.getCurrentUserId(request));
            return Result.fail("添加失败");
        }
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/user/list")
    public Result<UserPageResponse> listUsers(HttpServletRequest request, @Validated UserPageRequest pageRequest) {
        log.info("=== 收到分页查询用户列表请求 ===");
        log.info("current: {}, pageSize: {}", pageRequest.getCurrent(), pageRequest.getPageSize());
        log.info("username: {}, phone: {}, role: {}",
                pageRequest.getUsername(), UserLoginResponse.maskPhone(pageRequest.getPhone()), pageRequest.getRole());

        String errorMessage = authUtil.validateAdminPermission(request);
        if (errorMessage != null) {
            return Result.fail(errorMessage);
        }

        try {
            Page<UserPO> userPage = userService.pageUsers(pageRequest);
            UserPageResponse response = UserPageResponse.fromPage(userPage);

            log.info("分页查询成功，总记录数：{}, 总页数：{}", response.getTotal(), response.getPages());
            return Result.success(response);
        } catch (Exception e) {
            log.error("分页查询用户列表失败", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }
}
