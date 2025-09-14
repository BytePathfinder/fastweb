package com.company.fastweb.core.data.controller;

import com.company.fastweb.core.common.model.ApiResult;
import com.company.fastweb.core.data.model.vo.DataSourceInfoVO;
import com.company.fastweb.core.data.service.DataSourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 数据源管理控制器
 * 暂时禁用 - 需要多数据源依赖
 *
 * @author FastWeb
 */
// @RestController
// @RequestMapping("/api/admin/datasource")
// @RequiredArgsConstructor
// @ConditionalOnBean(DataSourceService.class)
public class DataSourceController {
    
    // 暂时禁用所有功能，需要多数据源支持
    
}