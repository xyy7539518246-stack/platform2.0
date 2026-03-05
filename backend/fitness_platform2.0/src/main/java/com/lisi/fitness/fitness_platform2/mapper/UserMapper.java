package com.lisi.fitness.fitness_platform2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户映射器
 */
public interface UserMapper extends BaseMapper<UserPO> {

    UserPO findByUsername(@Param("username") String username);

    UserPO findByPhone(@Param("phone") String phone);

    UserPO findByEmail(@Param("email") String email);
}
