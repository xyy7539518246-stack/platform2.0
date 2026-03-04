package com.lisi.fitness.fitness_platform2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 锻炼动作数据访问层接口（Mapper）
 * 继承 MyBatis-Plus 的 BaseMapper，获得基础的 CRUD 操作能力
 * 同时提供自定义的数据库查询方法
 */
@Mapper
public interface ExerciseActionMapper extends BaseMapper<ExerciseActionPO> {

    /**
     * 根据目标肌群查询锻炼动作列表
     * 用于筛选指定肌群的训练动作，支持按部位分类查询
     * @param targetMuscle 目标肌群名称，如"胸部"、"背部"、"腿部"等
     * @return 返回符合条件的所有锻炼动作列表
     *
     * SQL 实现参考 ExerciseActionMapper.xml 中的 selectByTargetMuscle 方法
     */
    List<ExerciseActionPO> selectByTargetMuscle(@Param("targetMuscle") String targetMuscle);
}
