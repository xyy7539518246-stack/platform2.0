package com.lisi.fitness.fitness_platform2.entity.PO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.lisi.fitness.fitness_platform2.constant.enums.GradeEnum;
import com.lisi.fitness.fitness_platform2.handler.CommonEnumTypeHandler;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.apache.ibatis.type.Alias;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lisi.fitness.fitness_platform2.constant.enums.RoleEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.GenderEnum;
import com.lisi.fitness.fitness_platform2.constant.enums.StatusEnum;
import org.springframework.format.annotation.DateTimeFormat;

import javax.annotation.PostConstruct;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：sys_user
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Alias("User")
@TableName("sys_user")
public class UserPO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户 ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Long userId;

    /**
     * 用户名（唯一）
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 年龄
     */
    @NotNull(message = "年龄不能为空")
    @Min(value = 0, message = "年龄不能小于0岁")
    @Max(value = 120, message = "年龄不能大于120岁")
    private Integer age;

    /**
     * 生日
     */
    @TableField("birthday")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Shanghai")
    private LocalDate birthday;

    /**
     * 性别（男/女/未知）
     */
    @TableField(typeHandler = CommonEnumTypeHandler.class)
    @NotNull(message = "性别不能为空")
    private GenderEnum gender;

    /**
     * 角色（user/admin）
     */
    @TableField(typeHandler = CommonEnumTypeHandler.class)
    @Builder.Default
    private  RoleEnum role = RoleEnum.USER;

    /**
     * 健身等级（BEGINNER/INTERMEDIATE/ADVANCED/EXPERT）
     */
    @TableField(typeHandler = CommonEnumTypeHandler.class)
    private GradeEnum grade;

    /**
     * 手机号（唯一，符合手机号格式）
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 身高（cm）
     */
    @NotNull(message = "身高不能为空")
    @DecimalMin(value = "0.1", message = "身高不能小于0.1m")
    @DecimalMax(value = "3.0", message = "身高不能大于3.0m")
    @Digits(integer = 1, fraction = 2, message = "身高格式不正确")
    private Double height;

    /**
     * 体重（kg）
     */
    @NotNull(message = "体重不能为空")
    @DecimalMin(value = "1.0", message = "体重必须大于 1.0 公斤")
    @DecimalMax(value = "500.0", message = "体重不能超过 500 公斤")
    @Digits(integer = 3, fraction = 1, message = "体重格式不正确")
    private Double weight;
    /**
     * 健身目标
     */
    @TableField("fitness_goal")
    @Builder.Default
    private String fitnessGoal="";
    /**
     * 盐值（暂时不用）
     */
    @TableField("version")
    private Integer version;

    /**
     * JWT 密钥（暂时不用）
     */
    @TableField("jwt_secret")
    private String jwtSecret;

    /**
     * Token 过期时间（暂时不用）
     */
    @TableField(exist = false)
    private Long tokenExpireTime;
    /**
     * 注册时间
     */
    @TableField("register_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime registerTime;

    /**
     * 登录时间
     */
    @TableField("login_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime loginTime;

    /**
     * 账号状态（NORMAL/LOCKED/DISABLED）
     */
    @TableField(typeHandler = CommonEnumTypeHandler.class)
    private StatusEnum status;

    /**
     * 逻辑删除（true=删除，false=存在）
     */
    private Boolean isDeleted;

    /**
     * 邮箱（非必填）
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 密码（BCrypt 加密存储）
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在 6-20 位之间")
    private String password;

    @PostConstruct
    public void init() {
        if (this.role == null) {
            this.role = RoleEnum.USER;
        }
    }
}
