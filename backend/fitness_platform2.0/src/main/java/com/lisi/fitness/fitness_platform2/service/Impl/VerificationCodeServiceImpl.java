package com.lisi.fitness.fitness_platform2.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lisi.fitness.fitness_platform2.entity.PO.VerificationCodePO;
import com.lisi.fitness.fitness_platform2.mapper.VerificationCodeMapper;
import com.lisi.fitness.fitness_platform2.service.VerificationCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * 验证码服务实现类
 */
@Slf4j
@Service
public class VerificationCodeServiceImpl extends ServiceImpl<VerificationCodeMapper, VerificationCodePO>
        implements VerificationCodeService {

    @Autowired
    private VerificationCodeMapper verificationCodeMapper;

    /**
     * 验证码长度
     */
    private static final int CODE_LENGTH = 6;

    /**
     * 验证码有效期（分钟）
     */
    private static final int EXPIRE_MINUTES = 10;

    /**
     * 重发间隔（秒）
     */
    private static final int RESEND_INTERVAL_SECONDS = 60;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean sendVerificationCode(String account, String type) {
        if (account == null || account.trim().isEmpty()) {
            throw new IllegalArgumentException("账号不能为空");
        }

        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("验证码类型不能为空");
        }

        // 检查是否频繁发送（60 秒内只能发送一次）
        VerificationCodePO latestCode = verificationCodeMapper.findLatestByAccountAndType(account, type);
        if (latestCode != null && !latestCode.getIsUsed()) {
            LocalDateTime now = LocalDateTime.now();
            long secondsSinceLastSend = latestCode.getCreateTime().until(now, java.time.temporal.ChronoUnit.SECONDS);
            if (secondsSinceLastSend < RESEND_INTERVAL_SECONDS) {
                long waitSeconds = RESEND_INTERVAL_SECONDS - secondsSinceLastSend;
                throw new IllegalArgumentException("操作过于频繁，请等待 " + waitSeconds + " 秒后再试");
            }
        }

        // 生成 6 位数字验证码
        String code = generateCode();

        // 保存验证码到数据库
        VerificationCodePO verificationCode = new VerificationCodePO();
        verificationCode.setAccount(account);
        verificationCode.setCode(code);
        verificationCode.setType(type);
        verificationCode.setExpireTime(LocalDateTime.now().plusMinutes(EXPIRE_MINUTES));
        verificationCode.setIsUsed(false);
        verificationCode.setIsDeleted(false);
        verificationCode.setCreateTime(LocalDateTime.now());
        verificationCode.setUpdateTime(LocalDateTime.now());

        boolean success = save(verificationCode);

        if (success) {
            log.info("向账号 {} 发送验证码：{}（类型：{}, 过期时间：{}）",
                    account, code, type, verificationCode.getExpireTime());

            // TODO: 这里调用短信服务发送短信
            // 示例：smsService.send(account, "您的验证码是：" + code + "，10 分钟内有效");
            // 开发环境可以打印到日志，生产环境务必删除这行！
            log.warn("【开发环境】验证码已打印到日志，生产环境请删除此行并接入短信服务！");
        }

        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean verifyCode(String account, String code, String type) {
        if (account == null || account.trim().isEmpty()) {
            throw new IllegalArgumentException("账号不能为空");
        }

        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("验证码不能为空");
        }

        // 查询最新的未使用验证码
        VerificationCodePO verificationCode = verificationCodeMapper.findLatestByAccountAndType(account, type);

        if (verificationCode == null) {
            throw new IllegalArgumentException("请先获取验证码");
        }

        if (verificationCode.getIsUsed()) {
            throw new IllegalArgumentException("验证码已使用，请重新获取");
        }

        if (LocalDateTime.now().isAfter(verificationCode.getExpireTime())) {
            throw new IllegalArgumentException("验证码已过期，请重新获取");
        }

        if (!verificationCode.getCode().equals(code)) {
            throw new IllegalArgumentException("验证码错误");
        }

        // 标记为已使用
        verificationCode.setIsUsed(true);
        verificationCode.setUpdateTime(LocalDateTime.now());
        updateById(verificationCode);

        log.info("账号 {} 验证码验证通过", account);
        return true;
    }

    /**
     * 生成 6 位数字验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}