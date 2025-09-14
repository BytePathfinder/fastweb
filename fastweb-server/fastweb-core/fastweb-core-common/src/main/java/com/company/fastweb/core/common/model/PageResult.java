package com.company.fastweb.core.common.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页结果封装
 *
 * @author FastWeb
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页码
     */
    private Integer current;

    /**
     * 每页大小
     */
    private Integer size;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Integer pages;

    /**
     * 数据列表
     */
    private List<T> records;

    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;

    /**
     * 是否有下一页
     */
    private Boolean hasNext;

    /**
     * 构造分页结果
     */
    public static <T> PageResult<T> of(Integer current, Integer size, Long total, List<T> records) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setCurrent(current);
        pageResult.setSize(size);
        pageResult.setTotal(total);
        pageResult.setRecords(records != null ? records : Collections.emptyList());
        
        // 计算总页数
        int pages = total == 0 ? 0 : (int) Math.ceil((double) total / size);
        pageResult.setPages(pages);
        
        // 计算是否有上一页和下一页
        pageResult.setHasPrevious(current > 1);
        pageResult.setHasNext(current < pages);
        
        return pageResult;
    }

    /**
     * 空分页结果
     */
    public static <T> PageResult<T> empty() {
        return of(1, 10, 0L, Collections.emptyList());
    }

    /**
     * 空分页结果
     */
    public static <T> PageResult<T> empty(Integer current, Integer size) {
        return of(current, size, 0L, Collections.emptyList());
    }

    /**
     * 转换分页结果类型
     */
    public <R> PageResult<R> convert(List<R> convertedRecords) {
        return PageResult.of(this.current, this.size, this.total, convertedRecords);
    }

    /**
     * 是否为空
     */
    public boolean isEmpty() {
        return records == null || records.isEmpty();
    }

    /**
     * 是否不为空
     */
    public boolean isNotEmpty() {
        return !isEmpty();
    }

    /**
     * 获取记录数量
     */
    public int getRecordCount() {
        return records != null ? records.size() : 0;
    }
}