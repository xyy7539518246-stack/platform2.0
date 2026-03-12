package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 发送验证码请求 DTO
 */
@Data
public class SendVerificationCodeRequest {

    @NotBlank(message = "账号不能为空")
    private String account;

    @NotBlank(message = "验证码类型不能为空")
    private String type; // FORGOT_PASSWORD: 找回密码，LOGIN: 登录
}