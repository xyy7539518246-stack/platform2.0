package com.lisi.fitness.fitness_platform2.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lisi.fitness.fitness_platform2.entity.PO.ExerciseActionPO;
import com.lisi.fitness.fitness_platform2.mapper.ExerciseActionMapper;
import com.lisi.fitness.fitness_platform2.service.ExerciseActionService;
import org.springframework.stereotype.Service;

@Service
public class ExerciseActionServiceImpl extends ServiceImpl<ExerciseActionMapper, ExerciseActionPO> implements ExerciseActionService {
}