package com.lisi.fitness.fitness_platform2.controller;

import com.lisi.fitness.fitness_platform2.entity.DTO.request.UserRegisterRequest;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.service.UserService;
import com.lisi.fitness.fitness_platform2.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<Boolean> register(@RequestBody @Validated UserRegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return Result.fail("两次输入的密码不一致");
        }

        UserPO user = new UserPO();
        BeanUtils.copyProperties(request, user);

        userService.register(user);
        return Result.success(null);
    }
}
