package com.zhf.mall.dto.response;

import java.util.List;

/**
 * 统一分页响应包装结构，页码 {@code page} 从 1 开始。
 *
 * @param records 当前页的数据列表
 * @param page    当前页码（从 1 开始）
 * @param size    每页条数
 * @param total   符合条件的总记录数
 * @param pages   总页数
 * @param <T>     列表项数据类型
 */
public record PageResponseDTO<T>(
        List<T> records,
        long page,
        long size,
        long total,
        long pages
) {}
