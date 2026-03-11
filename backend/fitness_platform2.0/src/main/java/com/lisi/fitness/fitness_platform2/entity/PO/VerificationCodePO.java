package com.lisi.fitness.fitness_platform2.entity.PO;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 验证码持久化对象
 */
@Data
@TableName("verification_code")
public class VerificationCodePO {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 账号（手机号/邮箱）
     */
    private String account;

    /**
     * 验证码
     */
    private String code;

    /**
     * 类型（FORGOT_PASSWORD: 找回密码，LOGIN: 登录）
     */
    private String type;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 是否已使用（0: 未使用，1: 已使用）
     */
    private Boolean isUsed;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逻辑删除（0: 未删除，1: 已删除）
     */
    @TableLogic
    private Boolean isDeleted;
}
