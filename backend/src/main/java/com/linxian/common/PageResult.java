package com.linxian.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 干净的分页响应体，屏蔽 MyBatis Plus IPage 的内部字段。
 * <p>
 * 对比原生 IPage，不暴露 {@code optimizeCountSql / maxLimit / countId / searchCount} 等序列化噪音。
 *
 * @param <T> 列表元素类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页结果")
public class PageResult<T> {

    @Schema(description = "当前页数据", example = "[]")
    private List<T> records;

    @Schema(description = "总记录数", example = "158")
    private long total;

    @Schema(description = "当前页码", example = "1")
    private long page;

    @Schema(description = "每页条数", example = "20")
    private long size;

    @Schema(description = "总页数", example = "8")
    private long pages;

    /**
     * 从 MyBatis Plus IPage 构建（元素不变）
     */
    public static <T> PageResult<T> of(IPage<T> iPage) {
        return new PageResult<>(
                iPage.getRecords(),
                iPage.getTotal(),
                iPage.getCurrent(),
                iPage.getSize(),
                iPage.getPages()
        );
    }

    /**
     * 从 MyBatis Plus IPage 构建，同时转换每一条记录
     */
    public static <E, V> PageResult<V> of(IPage<E> iPage, Function<E, V> converter) {
        List<V> records = iPage.getRecords() == null
                ? Collections.emptyList()
                : iPage.getRecords().stream().map(converter).collect(Collectors.toList());
        return new PageResult<>(
                records,
                iPage.getTotal(),
                iPage.getCurrent(),
                iPage.getSize(),
                iPage.getPages()
        );
    }
}
