package com.company.fastweb.core.doc.controller;

import com.company.fastweb.core.common.model.ApiResult;
import com.company.fastweb.core.doc.model.ApiDocInfo;
import com.company.fastweb.core.doc.service.DocService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * API文档管理控制器
 *
 * @author FastWeb
 */
@RestController
@RequestMapping("/api/doc")
public class DocController {

    @Autowired
    private DocService docService;

    /**
     * 获取所有API文档
     */
    @GetMapping("/apis")
    public ApiResult<List<ApiDocInfo>> getAllApis() {
        List<ApiDocInfo> apis = docService.getAllApiDocs();
        return ApiResult.success("获取成功", apis);
    }

    /**
     * 根据分组获取API文档
     */
    @GetMapping("/apis/group/{group}")
    public ApiResult<List<ApiDocInfo>> getApisByGroup(@PathVariable String group) {
        List<ApiDocInfo> apis = docService.getApiDocsByGroup(group);
        return ApiResult.success("获取成功", apis);
    }

    /**
     * 根据标签获取API文档
     */
    @GetMapping("/apis/tag/{tag}")
    public ApiResult<List<ApiDocInfo>> getApisByTag(@PathVariable String tag) {
        List<ApiDocInfo> apis = docService.getApiDocsByTag(tag);
        return ApiResult.success("获取成功", apis);
    }

    /**
     * 搜索API文档
     */
    @GetMapping("/apis/search")
    public ApiResult<List<ApiDocInfo>> searchApis(@RequestParam String keyword) {
        List<ApiDocInfo> apis = docService.searchApiDocs(keyword);
        return ApiResult.success("搜索成功", apis);
    }

    /**
     * 获取API统计信息
     */
    @GetMapping("/statistics")
    public ApiResult<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = docService.getApiStatistics();
        return ApiResult.success("获取成功", stats);
    }

    /**
     * 导出API文档
     */
    @PostMapping("/export")
    public ApiResult<String> exportDocs(
            @RequestParam(defaultValue = "json") String format,
            @RequestParam(required = false) String group) {
        String filePath = docService.exportApiDocs(format, group);
        return ApiResult.success("导出成功", filePath);
    }

    /**
     * 生成API变更日志
     */
    @PostMapping("/changelog")
    public ApiResult<String> generateChangeLog(
            @RequestParam String fromVersion,
            @RequestParam String toVersion) {
        String changeLog = docService.generateChangeLog(fromVersion, toVersion);
        return ApiResult.success("生成成功", changeLog);
    }

    /**
     * 验证API文档完整性
     */
    @GetMapping("/validate")
    public ApiResult<Map<String, Object>> validateDocs() {
        Map<String, Object> validation = docService.validateApiDocs();
        return ApiResult.success("验证完成", validation);
    }

    /**
     * 获取分组信息
     */
    @GetMapping("/groups")
    public ApiResult<List<Map<String, Object>>> getGroups() {
        List<Map<String, Object>> groups = docService.getGroups();
        return ApiResult.success("获取成功", groups);
    }

    /**
     * 获取标签信息
     */
    @GetMapping("/tags")
    public ApiResult<List<Map<String, Object>>> getTags() {
        List<Map<String, Object>> tags = docService.getTags();
        return ApiResult.success("获取成功", tags);
    }

    /**
     * 刷新文档缓存
     */
    @PostMapping("/refresh")
    public ApiResult<Void> refreshCache() {
        docService.refreshCache();
        return ApiResult.success("刷新成功");
    }
}