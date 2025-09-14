package com.company.fastweb.core.data.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.company.fastweb.core.common.model.PageQuery;
import com.company.fastweb.core.common.model.PageResult;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 基础Service接口
 * 扩展MyBatis-Plus的IService，提供更多便捷方法
 *
 * @param <T> 实体类型
 * @author FastWeb
 */
public interface BaseService<T> extends IService<T> {

    /**
     * 分页查询
     *
     * @param pageQuery 分页查询参数
     * @return 分页结果
     */
    PageResult<T> page(PageQuery pageQuery);

    /**
     * 分页查询
     *
     * @param pageQuery 分页查询参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    PageResult<T> page(PageQuery pageQuery, QueryWrapper<T> queryWrapper);

    /**
     * 分页查询
     *
     * @param pageQuery 分页查询参数
     * @param queryWrapper Lambda查询条件
     * @return 分页结果
     */
    PageResult<T> page(PageQuery pageQuery, LambdaQueryWrapper<T> queryWrapper);

    /**
     * 根据ID检查记录是否存在
     *
     * @param id 主键ID
     * @return 是否存在
     */
    boolean existsById(Serializable id);

    /**
     * 根据条件检查记录是否存在
     *
     * @param queryWrapper 查询条件
     * @return 是否存在
     */
    boolean exists(QueryWrapper<T> queryWrapper);

    /**
     * 根据条件检查记录是否存在
     *
     * @param queryWrapper Lambda查询条件
     * @return 是否存在
     */
    boolean exists(LambdaQueryWrapper<T> queryWrapper);

    /**
     * 保存或更新
     * 如果实体ID为空，则新增；否则更新
     *
     * @param entity 实体
     * @return 操作结果
     */
    boolean saveOrUpdate(T entity);

    /**
     * 批量保存或更新
     *
     * @param entityList 实体列表
     * @return 操作结果
     */
    boolean saveOrUpdateBatch(Collection<T> entityList);

    /**
     * 根据ID获取实体（如果不存在抛出异常）
     *
     * @param id 主键ID
     * @return 实体
     * @throws IllegalArgumentException 如果实体不存在
     */
    T getByIdRequired(Serializable id);

    /**
     * 根据条件获取单个实体（如果不存在抛出异常）
     *
     * @param queryWrapper 查询条件
     * @return 实体
     * @throws IllegalArgumentException 如果实体不存在
     */
    T getOneRequired(QueryWrapper<T> queryWrapper);

    /**
     * 根据条件获取单个实体（如果不存在抛出异常）
     *
     * @param queryWrapper Lambda查询条件
     * @return 实体
     * @throws IllegalArgumentException 如果实体不存在
     */
    T getOneRequired(LambdaQueryWrapper<T> queryWrapper);

    /**
     * 根据字段获取唯一记录
     *
     * @param fieldName 字段名
     * @param value 字段值
     * @return 实体，如果不存在返回null
     */
    T getByField(String fieldName, Object value);

    /**
     * 根据字段获取记录列表
     *
     * @param fieldName 字段名
     * @param value 字段值
     * @return 实体列表
     */
    List<T> listByField(String fieldName, Object value);

    /**
     * 根据字段删除记录
     *
     * @param fieldName 字段名
     * @param value 字段值
     * @return 删除数量
     */
    boolean removeByField(String fieldName, Object value);

    /**
     * 计数查询
     *
     * @param queryWrapper 查询条件
     * @return 记录数量
     */
    long count(QueryWrapper<T> queryWrapper);

    /**
     * 计数查询
     *
     * @param queryWrapper Lambda查询条件
     * @return 记录数量
     */
    long count(LambdaQueryWrapper<T> queryWrapper);
}