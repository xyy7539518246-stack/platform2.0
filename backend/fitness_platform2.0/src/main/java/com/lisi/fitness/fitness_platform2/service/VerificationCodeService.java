package com.lisi.fitness.fitness_platform2.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lisi.fitness.fitness_platform2.entity.PO.VerificationCodePO;

/**
 * 验证码服务接口
 */
public interface VerificationCodeService extends IService<VerificationCodePO> {

    /**
     * 发送验证码
     * @param account 账号（手机号/邮箱）
     * @param type 类型（FORGOT_PASSWORD, LOGIN）
     * @return 是否发送成功
     */
    boolean sendVerificationCode(String account, String type);

    /**
     * 验证验证码
     * @param account 账号
     * @param code 验证码
     * @param type 类型
     * @return 是否验证通过
     */
    boolean verifyCode(String account, String code, String type);
}