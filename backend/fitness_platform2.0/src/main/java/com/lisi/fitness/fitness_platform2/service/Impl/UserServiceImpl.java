package com.lisi.fitness.fitness_platform2.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lisi.fitness.fitness_platform2.constant.enums.GradeEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.RoleEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.StatusEnum;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import com.lisi.fitness.fitness_platform2.mapper.UserMapper;
import com.lisi.fitness.fitness_platform2.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, UserPO> implements UserService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//    @Autowired
//    private JwtUtil jwtUtil;
    /**
     * 用户注册
     *
     * @param user 用户信息
     * @return 是否注册成功
     */
    @Override
    public boolean register(UserPO user) {
        if (user.getUsername() == null || user.getPhone() == null) {
            throw new IllegalArgumentException("用户名和手机号不能为空");
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        if (!isPasswordStrong(user.getPassword())) {
            throw new IllegalArgumentException("密码强度不足，必须包含字母和数字");
        }

        UserPO existingUser = baseMapper.findByUsername(user.getUsername());
        if (existingUser != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        existingUser = baseMapper.findByPhone(user.getPhone());
        if (existingUser != null) {
            throw new IllegalArgumentException("手机号已被注册");
        }

        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            existingUser = baseMapper.findByEmail(user.getEmail());
            if (existingUser != null) {
                throw new IllegalArgumentException("邮箱已被注册");
            }
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(RoleEnum.USER);
        user.setStatus(StatusEnum.NORMAL);
        user.setGrade(GradeEnum.BEGINNER);
        user.setRegisterTime(LocalDateTime.now());
        user.setIsDeleted(false);

        return save(user);
    }
    /**
     * 验证密码强度（必须包含字母和数字）
     */
    @Override
    public UserPO findByUsername(String username) {
        return baseMapper.findByUsername(username);
    }

    @Override
    public UserPO findByPhone(String phone) {
        return baseMapper.findByPhone(phone);
    }
    @Override
    public UserPO findByEmail(String email) {
        return baseMapper.findByEmail(email);
    }
    /**
     * 验证密码强度（必须包含字母和数字）
     */
    private boolean isPasswordStrong(String password) {
        if (password.length() < 6) {
            return false;
        }
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        return hasLetter && hasDigit;
    }
    /**
     * 用户登录
     *
     * @param usernameOrPhone 用户名或手机号
     * @param password 密码
     * @return 登录成功的用户信息（包含 token）
     */
    @Override
    public UserPO login(String usernameOrPhone, String password) {
        if (usernameOrPhone == null || usernameOrPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名或手机号不能为空");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        UserPO user;
        if (usernameOrPhone.matches("^1[3-9]\\d{9}$")) {
            user = baseMapper.findByPhone(usernameOrPhone);
        } else {
            user = baseMapper.findByUsername(usernameOrPhone);
        }

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        if (user.getStatus() != StatusEnum.NORMAL) {
            throw new IllegalArgumentException("账号状态异常，无法登录");
        }
        user.setLoginTime(LocalDateTime.now());
        updateById(user);

        return user;
    }

    /**
     * 根据用户 ID 获取用户信息
     *
     * @param userId 用户 ID
     * @return 用户信息
     */
    @Override
    public UserPO getUserById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户 ID 不能为空");
        }
        UserPO user = getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return user;
    }
    /**
     * 更新用户信息
     *
     * @param userId 用户 ID
     * @param user 用户信息
     * @return 是否更新成功
     */
    @Override
    public boolean updateUserInfo(Long userId, UserPO user) {
        if (userId == null) {
            throw new IllegalArgumentException("用户 ID 不能为空");
        }

        UserPO existingUser = getById(userId);
        if (existingUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        if (user.getPhone() != null) {
            UserPO phoneUser = baseMapper.findByPhone(user.getPhone());
            if (phoneUser != null && !phoneUser.getUserId().equals(userId)) {
                throw new IllegalArgumentException("手机号已被其他用户注册");
            }
        }

        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            UserPO emailUser = baseMapper.findByEmail(user.getEmail());
            if (emailUser != null && !emailUser.getUserId().equals(userId)) {
                throw new IllegalArgumentException("邮箱已被其他用户注册");
            }
        }

        existingUser.setAge(user.getAge());
        existingUser.setBirthday(user.getBirthday());
        existingUser.setGender(user.getGender());
        existingUser.setPhone(user.getPhone());
        existingUser.setHeight(user.getHeight());
        existingUser.setWeight(user.getWeight());
        existingUser.setFitness_goal(user.getFitness_goal());
        existingUser.setGrade(user.getGrade());
        existingUser.setEmail(user.getEmail());

        return updateById(existingUser);
    }

}
