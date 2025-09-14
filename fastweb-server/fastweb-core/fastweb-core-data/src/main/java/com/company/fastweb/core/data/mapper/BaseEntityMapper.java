package com.company.fastweb.core.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 基础Mapper接口
 * 继承MyBatis-Plus的BaseMapper，提供基础的CRUD操作
 *
 * @param <T> 实体类型
 * @author FastWeb
 */
public interface BaseEntityMapper<T> extends BaseMapper<T> {
    
    // 可以在这里添加通用的自定义方法
    
}