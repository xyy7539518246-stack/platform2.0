package com.lisi.fitness.fitness_platform2.entity.DTO.response;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lisi.fitness.fitness_platform2.entity.PO.UserPO;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.util.List;

/**
 * 用户分页查询响应 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPageResponse {

    /**
     * 当前页码
     */
    private Long current;

    /**
     * 每页大小
     */
    private Long pageSize;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 用户列表
     */
    private List<UserPO> records;

    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;

    /**
     * 是否有下一页
     */
    private Boolean hasNext;

    /**
     * 从 MyBatis-Plus Page 构建 UserPageResponse
     */
    public static UserPageResponse fromPage(Page<UserPO> page) {
        return UserPageResponse.builder()
                .current(page.getCurrent())
                .pageSize(page.getSize())
                .total(page.getTotal())
                .pages(page.getPages())
                .records(page.getRecords())
                .hasPrevious(page.hasPrevious())
                .hasNext(page.hasNext())
                .build();
    }
}
