package com.lisi.fitness.fitness_platform2.entity.DTO.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.lisi.fitness.fitness_platform2.constant.enums.GenderEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.GradeEnum;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户注册请求 DTO
 */

@Data
public class UserRegisterRequest {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度必须在 3-20 位之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在 6-20 位之间")
    private String password;

    @NotBlank(message = "密码不能为空")
    private String confirmPassword;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    // 新增：验证码字段
    @NotBlank(message = "验证码不能为空")
    private String verificationCode;

    @NotNull(message = "年龄不能为空")
    @Min(value = 0, message = "年龄不能小于 0 岁")
    @Max(value = 120, message = "年龄不能大于 120 岁")
    private Integer age;

    @Past(message = "生日必须在当前日期之前")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private LocalDate birthday;

    @NotNull(message = "性别不能为空")
    private GenderEnum gender;

    @NotNull(message = "身高不能为空")
    @DecimalMin(value = "0.1", message = "身高不能小于 0.1m")
    @DecimalMax(value = "3.0", message = "身高不能大于 3.0m")
    @Digits(integer = 1, fraction = 2, message = "身高格式不正确")
    private Double height;

    @NotNull(message = "体重不能为空")
    @DecimalMin(value = "1.0", message = "体重必须大于 1.0 公斤")
    @DecimalMax(value = "500.0", message = "体重不能超过 500 公斤")
    @Digits(integer = 3, fraction = 1, message = "体重格式不正确")
    private Double weight;

    private String fitnessGoal;

    private GradeEnum grade;

    @Email(message = "邮箱格式不正确")
    private String email;
}
