package com.lisi.fitness.fitness_platform2.controller;

import com.lisi.fitness.fitness_platform2.entity.DTO.request.SendVerificationCodeRequest;
import com.lisi.fitness.fitness_platform2.service.VerificationCodeService;
import com.lisi.fitness.fitness_platform2.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 验证码控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class VerificationCodeController {

    @Autowired
    private VerificationCodeService verificationCodeService;

    /**
     * 发送验证码
     */
    @PostMapping("/send-code")
    public Result<Boolean> sendVerificationCode(@RequestBody @Validated SendVerificationCodeRequest request) {
        log.info("=== 收到发送验证码请求 ===");
        log.info("account: {}, type: {}", request.getAccount(), request.getType());

        try {
            boolean success = verificationCodeService.sendVerificationCode(
                    request.getAccount(),
                    request.getType()
            );
            return Result.success(success);
        } catch (IllegalArgumentException e) {
            log.error("发送验证码失败：{}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("发送验证码异常", e);
            return Result.fail("发送失败");
        }
    }
}
