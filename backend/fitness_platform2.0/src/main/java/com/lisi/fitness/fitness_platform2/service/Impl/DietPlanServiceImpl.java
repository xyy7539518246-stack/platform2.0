package com.lisi.fitness.fitness_platform2.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lisi.fitness.fitness_platform2.entity.PO.DietPlanPO;
import com.lisi.fitness.fitness_platform2.mapper.DietPlanMapper;
import com.lisi.fitness.fitness_platform2.service.DietPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 饮食计划业务逻辑层实现类
 *
 * 功能说明：
 * 1. 继承 ServiceImpl，自动获得 CRUD 基础操作能力（save、updateById、getById、removeById 等）
 * 2. 关联 DietPlanMapper 和 DietPlanPO，建立完整的数据库操作链路
 * 3. 添加事务管理，确保数据库操作的原子性和一致性
 * 4. 可以在此基础上扩展自定义的业务逻辑方法
 *
 * @author Fitness Platform Team
 * @version 1.0
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DietPlanServiceImpl extends ServiceImpl<DietPlanMapper, DietPlanPO> implements DietPlanService {

    /**
     * 说明：
     * - 当前类继承了 ServiceImpl，已经自动实现了所有基础的 CRUD 方法
     * - @Transactional 注解确保所有数据库操作都在事务中执行
     *   - rollbackFor = Exception.class 表示发生任何异常都回滚事务
     * - 如果未来需要扩展自定义业务逻辑，可以在此添加具体方法
     *
     * 已继承的常用方法包括：
     * 1. save(DietPlanPO entity) - 保存单个记录
     * 2. saveBatch(Collection<DietPlanPO> entityList) - 批量保存
     * 3. updateById(DietPlanPO entity) - 根据 ID 更新
     * 4. update(UpdateWrapper<DietPlanPO> updateWrapper) - 条件更新
     * 5. getById(Serializable id) - 根据 ID 查询
     * 6. list(QueryWrapper<DietPlanPO> queryWrapper) - 条件查询列表
     * 7. page(Page<DietPlanPO> page, QueryWrapper<DietPlanPO> queryWrapper) - 分页查询
     * 8. removeById(Serializable id) - 根据 ID 删除（逻辑删除）
     * 9. remove(Wrapper<DietPlanPO> queryWrapper) - 条件删除
     * 10. count(QueryWrapper<DietPlanPO> queryWrapper) - 统计数量
     *
     * 所有这些方法都已经：
     * - 被 @Transactional 注解管理
     * - 支持 MyBatis-Plus 的自动填充功能（createTime、updateTime）
     * - 支持逻辑删除（is_deleted 字段）
     */

}
