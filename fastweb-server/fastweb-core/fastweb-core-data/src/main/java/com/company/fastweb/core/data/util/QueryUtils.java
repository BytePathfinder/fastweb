package com.company.fastweb.core.data.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;

import java.util.Collection;

/**
 * MyBatis-Plus 查询工具类
 * 提供便捷的查询条件构建方法
 *
 * @author FastWeb
 */
public class QueryUtils {

    /**
     * 创建 LambdaQueryWrapper
     */
    public static <T> LambdaQueryWrapper<T> lambdaQuery() {
        return new LambdaQueryWrapper<>();
    }

    /**
     * 创建 QueryWrapper
     */
    public static <T> QueryWrapper<T> query() {
        return new QueryWrapper<>();
    }

    /**
     * 等于条件（值不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> eq(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Object val) {
        return wrapper.eq(val != null, column, val);
    }

    /**
     * 等于条件（字符串不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> eq(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, String val) {
        return wrapper.eq(StringUtils.isNotBlank(val), column, val);
    }

    /**
     * 不等于条件（值不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> ne(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Object val) {
        return wrapper.ne(val != null, column, val);
    }

    /**
     * 模糊查询条件（字符串不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> like(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, String val) {
        return wrapper.like(StringUtils.isNotBlank(val), column, val);
    }

    /**
     * 左模糊查询条件（字符串不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> likeLeft(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, String val) {
        return wrapper.likeLeft(StringUtils.isNotBlank(val), column, val);
    }

    /**
     * 右模糊查询条件（字符串不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> likeRight(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, String val) {
        return wrapper.likeRight(StringUtils.isNotBlank(val), column, val);
    }

    /**
     * 大于条件（值不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> gt(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Object val) {
        return wrapper.gt(val != null, column, val);
    }

    /**
     * 大于等于条件（值不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> ge(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Object val) {
        return wrapper.ge(val != null, column, val);
    }

    /**
     * 小于条件（值不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> lt(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Object val) {
        return wrapper.lt(val != null, column, val);
    }

    /**
     * 小于等于条件（值不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> le(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Object val) {
        return wrapper.le(val != null, column, val);
    }

    /**
     * IN条件（集合不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> in(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Collection<?> coll) {
        return wrapper.in(coll != null && !coll.isEmpty(), column, coll);
    }

    /**
     * NOT IN条件（集合不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> notIn(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Collection<?> coll) {
        return wrapper.notIn(coll != null && !coll.isEmpty(), column, coll);
    }

    /**
     * BETWEEN条件（值不为空时添加）
     */
    public static <T> LambdaQueryWrapper<T> between(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column, Object val1, Object val2) {
        return wrapper.between(val1 != null && val2 != null, column, val1, val2);
    }

    /**
     * IS NULL条件
     */
    public static <T> LambdaQueryWrapper<T> isNull(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column) {
        return wrapper.isNull(column);
    }

    /**
     * IS NOT NULL条件
     */
    public static <T> LambdaQueryWrapper<T> isNotNull(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column) {
        return wrapper.isNotNull(column);
    }

    /**
     * 升序排列
     */
    public static <T> LambdaQueryWrapper<T> orderByAsc(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column) {
        return wrapper.orderByAsc(column);
    }

    /**
     * 降序排列
     */
    public static <T> LambdaQueryWrapper<T> orderByDesc(LambdaQueryWrapper<T> wrapper, SFunction<T, ?> column) {
        return wrapper.orderByDesc(column);
    }

    /**
     * 多字段升序排列
     */
    @SafeVarargs
    public static <T> LambdaQueryWrapper<T> orderByAsc(LambdaQueryWrapper<T> wrapper, SFunction<T, ?>... columns) {
        for (SFunction<T, ?> column : columns) {
            wrapper.orderByAsc(column);
        }
        return wrapper;
    }

    /**
     * 多字段降序排列
     */
    @SafeVarargs
    public static <T> LambdaQueryWrapper<T> orderByDesc(LambdaQueryWrapper<T> wrapper, SFunction<T, ?>... columns) {
        for (SFunction<T, ?> column : columns) {
            wrapper.orderByDesc(column);
        }
        return wrapper;
    }

    /**
     * 限制返回条数
     */
    public static <T> LambdaQueryWrapper<T> last(LambdaQueryWrapper<T> wrapper, String lastSql) {
        return wrapper.last(lastSql);
    }

    /**
     * 构建一个简单的等值查询
     */
    public static <T> LambdaQueryWrapper<T> buildEqualQuery(SFunction<T, ?> column, Object value) {
        return QueryUtils.<T>lambdaQuery().eq(value != null, column, value);
    }

    /**
     * 构建一个简单的模糊查询
     */
    public static <T> LambdaQueryWrapper<T> buildLikeQuery(SFunction<T, ?> column, String value) {
        return QueryUtils.<T>lambdaQuery().like(StringUtils.isNotBlank(value), column, value);
    }

    /**
     * 构建一个范围查询
     */
    public static <T> LambdaQueryWrapper<T> buildRangeQuery(SFunction<T, ?> column, Object start, Object end) {
        LambdaQueryWrapper<T> wrapper = QueryUtils.lambdaQuery();
        if (start != null) {
            wrapper.ge(column, start);
        }
        if (end != null) {
            wrapper.le(column, end);
        }
        return wrapper;
    }
}