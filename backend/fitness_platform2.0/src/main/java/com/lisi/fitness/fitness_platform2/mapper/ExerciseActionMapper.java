package com.lisi.fitness.fitness_platform2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 锻炼动作 Mapper 接口
 * <p>
 * 该接口继承 MyBatis-Plus 的 {@link BaseMapper}，自动获得单表的增删改查能力。
 * 在此基础上，可扩展自定义的复杂查询逻辑，以满足业务场景需求。
 * </p >
 *
 * @author [你的名字]
 * @since 2026-03-04
 */
@Mapper
public interface ExerciseActionMapper extends BaseMapper<ExerciseActionPO> {

    /**
     * 根据目标肌群名称，查询对应的锻炼动作集合
     * <p>
     * 用于前端按身体部位（如胸部、背部、腿部等）筛选训练动作，
     * 返回所有目标肌群匹配的动作列表，支持后续分页或排序处理。
     * </p >
     *
     * @param targetMuscle 目标肌群名称（如“胸部”“背部”“腿部”）
     * @return 匹配该肌群的所有锻炼动作列表，无匹配时返回空列表
     * @see com.lisi.fitness.fitness_platform2.mapper.xml.ExerciseActionMapper.xml 中的 SQL 实现
     */
    List<ExerciseActionPO> selectByTargetMuscle(@Param("targetMuscle") String targetMuscle);
}