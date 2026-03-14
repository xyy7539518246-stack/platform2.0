package com.lisi.fitness.fitness_platform2.entity.DTO.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.lisi.fitness.fitness_platform2.constant.enums.GenderEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.GradeEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.RoleEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户登录响应 DTO（敏感信息已脱敏）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLoginResponse {

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 手机号（脱敏：中间 4 位用*代替）
     */
    private String phone;

    /**
     * 邮箱（脱敏：前 3 位 +***+ 后缀）
     */
    private String email;

    /**
     * 性别
     */
    private GenderEnum gender;

    /**
     * 角色
     */
    private RoleEnum role;

    /**
     * 健身等级
     */
    private GradeEnum grade;

    /**
     * 账号状态
     */
    private StatusEnum status;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 身高
     */
    private Double height;

    /**
     * 体重
     */
    private Double weight;


    /**
     * 生日
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private java.time.LocalDate birthday;

    /**
     * 注册时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime registerTime;

    /**
     * 最后登录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime loginTime;
    /**
     * 健身目标
     */
    private String fitnessGoal;

    /**
     * JWT Token
     */
    private String token;

    /**
     * Token 类型
     */
    private String tokenType = "Bearer";

    /**
     * 过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime expirationTime;

    /**
     * 用户的健身计划列表（按 planOrder 排序）
     */
    private List<FitnessPlanSummaryResponse> fitnessPlans;

    /**
     * 脱敏手机号：138****1234
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
    }

    /**
     * 脱敏邮箱：abc***@example.com
     */
    public static String maskEmail(String email) {
        if (email == null || email.isEmpty()) {
            return email;
        }
        int atIndex = email.indexOf("@");
        if (atIndex <= 3) {
            return email;
        }
        String prefix = email.substring(0, 3);
        String suffix = email.substring(atIndex);
        return prefix + "***" + suffix;
    }
}
