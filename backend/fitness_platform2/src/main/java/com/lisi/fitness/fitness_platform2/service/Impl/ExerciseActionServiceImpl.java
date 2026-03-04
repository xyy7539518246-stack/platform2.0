package com.lisi.fitness.fitness_platform2.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import com.lisi.fitness.fitness_platform2.mapper.ExerciseActionMapper;
import com.lisi.fitness.fitness_platform2.service.ExerciseActionService;
import org.springframework.stereotype.Service;

/**
 * 锻炼动作业务逻辑层实现类
 * 继承 MyBatis-Plus 的 ServiceImpl，获得基础的 CRUD 操作能力
 * 实现 ExerciseActionService 接口，提供锻炼动作的业务处理功能
 *
 * 当前实现主要使用 MyBatis-Plus 提供的通用服务方法，
 * 如需自定义复杂业务逻辑，可在此添加具体实现方法
 */
@Service
public class ExerciseActionServiceImpl extends ServiceImpl<ExerciseActionMapper, ExerciseActionPO> implements ExerciseActionService {
    // 当前使用 MyBatis-Plus 提供的标准 CRUD 方法
    // 如需扩展自定义业务逻辑，可在此添加新方法
}
