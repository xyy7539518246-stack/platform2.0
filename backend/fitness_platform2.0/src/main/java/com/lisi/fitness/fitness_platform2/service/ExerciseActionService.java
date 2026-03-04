package com.lisi.fitness.fitness_platform2.service;

import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 锻炼动作业务逻辑层接口
 * 继承 MyBatis-Plus 的 IService 接口，获得标准的 CRUD 操作能力
 * 定义锻炼动作相关的业务处理规范，由实现类提供具体业务逻辑
 *
 * 通过继承 IService<ExerciseActionPO>，自动拥有以下类型的方法：
 * - 保存操作：save(), saveBatch()
 * - 删除操作：removeById(), removeByMap(), remove()
 * - 更新操作：updateById(), update()
 * - 查询操作：getById(), list(), listByMap(), count() 等
 */
public interface ExerciseActionService extends IService<ExerciseActionPO> {
    // 当前接口主要使用 MyBatis-Plus 提供的通用 CRUD 方法
    // 如需扩展自定义业务方法，可在此声明，例如：
    // List<ExerciseActionPO> selectByTargetMuscle(String targetMuscle);
}
