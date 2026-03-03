package com.lisi.fitness.fitness_platform2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ExerciseActionMapper extends BaseMapper<ExerciseActionPO> {
    List<ExerciseActionPO> selectByTargetMuscle(@Param("targetMuscle") String targetMuscle);
}