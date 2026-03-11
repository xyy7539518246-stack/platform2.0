package com.lisi.fitness.fitness_platform2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lisi.fitness.fitness_platform2.entity.PO.VerificationCodePO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 验证码 Mapper
 */
@Mapper
public interface VerificationCodeMapper extends BaseMapper<VerificationCodePO> {

    /**
     * 根据账号和类型查询最新的未使用验证码
     */
    @Select("SELECT * FROM verification_code WHERE account = #{account} AND type = #{type} AND is_used = 0 AND is_deleted = 0 ORDER BY create_time DESC LIMIT 1")
    VerificationCodePO findLatestByAccountAndType(@Param("account") String account, @Param("type") String type);
}
