package com.lisi.fitness.fitness_platform2.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 元对象字段自动填充处理器
 * 用于在数据库操作时自动填充公共字段（如创建时间、更新时间）
 * 实现 MetaObjectHandler 接口，重写插入和更新时的填充逻辑
 */
@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入操作时的字段填充方法
     * 当执行数据库 insert 操作时自动调用，填充 createTime 和 updateTime 字段
     * @param metaObject MyBatis 的元对象，包含待插入的对象信息
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        log.debug("开始插入填充...");
        // 使用严格模式填充 createTime 字段为当前时间
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        // 使用严格模式填充 updateTime 字段为当前时间
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }

    /**
     * 更新操作时的字段填充方法
     * 当执行数据库 update 操作时自动调用，仅填充 updateTime 字段
     * @param metaObject MyBatis 的元对象，包含待更新的对象信息
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        log.debug("开始更新填充...");
        // 使用严格模式填充 updateTime 字段为当前时间
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
