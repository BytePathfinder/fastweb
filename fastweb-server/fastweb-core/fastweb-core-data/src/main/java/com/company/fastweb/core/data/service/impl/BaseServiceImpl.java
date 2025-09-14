package com.company.fastweb.core.data.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.fastweb.core.common.model.PageQuery;
import com.company.fastweb.core.common.model.PageResult;
import com.company.fastweb.core.data.service.BaseService;
import com.company.fastweb.core.common.util.StringUtils;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 基础Service实现类
 * 继承MyBatis-Plus的ServiceImpl，提供通用的CRUD操作实现
 *
 * @param <M> Mapper类型
 * @param <T> 实体类型
 * @author FastWeb
 */
public class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements BaseService<T> {

    @Override
    public PageResult<T> page(PageQuery pageQuery) {
        return page(pageQuery, new QueryWrapper<>());
    }

    @Override
    public PageResult<T> page(PageQuery pageQuery, QueryWrapper<T> queryWrapper) {
        // 处理排序
        if (StringUtils.isNotBlank(pageQuery.getOrderBy())) {
            String orderSql = pageQuery.getOrderBySql();
            if (StringUtils.isNotBlank(orderSql)) {
                if ("desc".equalsIgnoreCase(pageQuery.getOrderDirection())) {
                    queryWrapper.orderByDesc(pageQuery.getOrderBy());
                } else {
                    queryWrapper.orderByAsc(pageQuery.getOrderBy());
                }
            }
        }

        // 创建分页对象
        Page<T> page = new Page<>(pageQuery.getCurrent().longValue(), pageQuery.getSize().longValue());
        
        // 执行分页查询
        IPage<T> pageResult = this.page(page, queryWrapper);
        
        // 转换为自定义分页结果
        return PageResult.of(
            (int) pageResult.getCurrent(),
            (int) pageResult.getSize(),
            pageResult.getTotal(),
            pageResult.getRecords()
        );
    }

    @Override
    public PageResult<T> page(PageQuery pageQuery, LambdaQueryWrapper<T> queryWrapper) {
        // 处理排序
        if (StringUtils.isNotBlank(pageQuery.getOrderBy())) {
            // 注意：LambdaQueryWrapper 不支持字符串字段名排序
            // 这里需要转换为 QueryWrapper 或者使用 last() 方法
            if ("desc".equalsIgnoreCase(pageQuery.getOrderDirection())) {
                queryWrapper.last("ORDER BY " + pageQuery.getOrderBy() + " DESC");
            } else {
                queryWrapper.last("ORDER BY " + pageQuery.getOrderBy() + " ASC");
            }
        }

        // 创建分页对象
        Page<T> page = new Page<>(pageQuery.getCurrent().longValue(), pageQuery.getSize().longValue());
        
        // 执行分页查询
        IPage<T> pageResult = this.page(page, queryWrapper);
        
        // 转换为自定义分页结果
        return PageResult.of(
            (int) pageResult.getCurrent(),
            (int) pageResult.getSize(),
            pageResult.getTotal(),
            pageResult.getRecords()
        );
    }

    @Override
    public boolean existsById(Serializable id) {
        return this.getById(id) != null;
    }

    @Override
    public boolean exists(QueryWrapper<T> queryWrapper) {
        return this.count(queryWrapper) > 0;
    }

    @Override
    public boolean exists(LambdaQueryWrapper<T> queryWrapper) {
        return this.count(queryWrapper) > 0;
    }

    @Override
    public boolean saveOrUpdate(T entity) {
        return super.saveOrUpdate(entity);
    }

    @Override
    public boolean saveOrUpdateBatch(Collection<T> entityList) {
        return super.saveOrUpdateBatch(entityList);
    }

    @Override
    public T getByIdRequired(Serializable id) {
        T entity = this.getById(id);
        if (entity == null) {
            throw new IllegalArgumentException("记录不存在，ID: " + id);
        }
        return entity;
    }

    @Override
    public T getOneRequired(QueryWrapper<T> queryWrapper) {
        T entity = this.getOne(queryWrapper);
        if (entity == null) {
            throw new IllegalArgumentException("记录不存在");
        }
        return entity;
    }

    @Override
    public T getOneRequired(LambdaQueryWrapper<T> queryWrapper) {
        T entity = this.getOne(queryWrapper);
        if (entity == null) {
            throw new IllegalArgumentException("记录不存在");
        }
        return entity;
    }

    @Override
    public T getByField(String fieldName, Object value) {
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(fieldName, value);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<T> listByField(String fieldName, Object value) {
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(fieldName, value);
        return this.list(queryWrapper);
    }

    @Override
    public boolean removeByField(String fieldName, Object value) {
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(fieldName, value);
        return this.remove(queryWrapper);
    }

    @Override
    public long count(QueryWrapper<T> queryWrapper) {
        return super.count(queryWrapper);
    }

    @Override
    public long count(LambdaQueryWrapper<T> queryWrapper) {
        return super.count(queryWrapper);
    }
}