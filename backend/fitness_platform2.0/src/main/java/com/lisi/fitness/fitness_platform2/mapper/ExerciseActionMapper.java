package com.lisi.fitness.fitness_platform2.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 健身动作数据访问层接口
 * 继承 MyBatis-Plus 的 BaseMapper，提供基础的 CRUD 操作
 */
@Mapper
public interface ExerciseActionMapper extends BaseMapper<ExerciseActionPO> {

    /**
     * 根据目标肌群查询健身动作列表
     *
     * @param targetMuscle 目标肌群名称（如：胸肌、背肌、腿部等）
     * @return 符合条件的健身动作列表
     */
    List<ExerciseActionPO> selectByTargetMuscle(@Param("targetMuscle") String targetMuscle);
}
