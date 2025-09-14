package com.company.fastweb.core.doc.service.impl;

import com.company.fastweb.core.doc.model.ApiDocInfo;
import com.company.fastweb.core.doc.service.DocService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * API文档服务实现类
 *
 * @author FastWeb
 */
@Service
public class DocServiceImpl implements DocService {

    // 文档缓存
    private final Map<String, List<ApiDocInfo>> docCache = new ConcurrentHashMap<>();
    
    // 模拟的API文档数据
    private final List<ApiDocInfo> mockApiDocs = initMockData();

    @Override
    public List<ApiDocInfo> getAllApiDocs() {
        return new ArrayList<>(mockApiDocs);
    }

    @Override
    public List<ApiDocInfo> getApiDocsByGroup(String group) {
        return docCache.computeIfAbsent("group:" + group, k ->
                mockApiDocs.stream()
                        .filter(api -> group.equals(api.getGroup()))
                        .collect(Collectors.toList())
        );
    }

    @Override
    public List<ApiDocInfo> getApiDocsByTag(String tag) {
        return docCache.computeIfAbsent("tag:" + tag, k ->
                mockApiDocs.stream()
                        .filter(api -> api.getTags() != null && api.getTags().contains(tag))
                        .collect(Collectors.toList())
        );
    }

    @Override
    public List<ApiDocInfo> searchApiDocs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllApiDocs();
        }
        
        String lowerKeyword = keyword.toLowerCase();
        return mockApiDocs.stream()
                .filter(api -> 
                    api.getName().toLowerCase().contains(lowerKeyword) ||
                    api.getDescription().toLowerCase().contains(lowerKeyword) ||
                    api.getPath().toLowerCase().contains(lowerKeyword)
                )
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getApiStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总API数量
        stats.put("totalApis", mockApiDocs.size());
        
        // 按HTTP方法统计
        Map<String, Long> methodStats = mockApiDocs.stream()
                .collect(Collectors.groupingBy(ApiDocInfo::getMethod, Collectors.counting()));
        stats.put("methodStats", methodStats);
        
        // 按分组统计
        Map<String, Long> groupStats = mockApiDocs.stream()
                .collect(Collectors.groupingBy(ApiDocInfo::getGroup, Collectors.counting()));
        stats.put("groupStats", groupStats);
        
        // 需要认证的API数量
        long authRequiredCount = mockApiDocs.stream()
                .mapToLong(api -> api.isRequireAuth() ? 1 : 0)
                .sum();
        stats.put("authRequiredApis", authRequiredCount);
        
        // 更新时间
        stats.put("lastUpdateTime", LocalDateTime.now());
        
        return stats;
    }

    @Override
    public String exportApiDocs(String format, String group) {
        List<ApiDocInfo> docsToExport = group != null ? 
                getApiDocsByGroup(group) : getAllApiDocs();
        
        // 生成导出文件名
        String fileName = "api_docs_" + 
                (group != null ? group + "_" : "") + 
                System.currentTimeMillis() + "." + format.toLowerCase();
        
        String exportPath = "/tmp/exports/" + fileName;
        
        // 这里应该实现实际的导出逻辑
        System.out.println("导出API文档: " + docsToExport.size() + " 个API，格式: " + format + "，文件: " + exportPath);
        
        return exportPath;
    }

    @Override
    public String generateChangeLog(String fromVersion, String toVersion) {
        StringBuilder changeLog = new StringBuilder();
        changeLog.append("API变更日志\\n");
        changeLog.append("版本: ").append(fromVersion).append(" -> ").append(toVersion).append("\\n");
        changeLog.append("生成时间: ").append(LocalDateTime.now()).append("\\n\\n");
        
        // 这里应该实现实际的版本比较逻辑
        changeLog.append("- 新增API: /api/user/profile\\n");
        changeLog.append("- 修改API: /api/user/update - 增加邮箱验证\\n");
        changeLog.append("- 废弃API: /api/legacy/old-endpoint\\n");
        
        return changeLog.toString();
    }

    @Override
    public Map<String, Object> validateApiDocs() {
        Map<String, Object> validation = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        for (ApiDocInfo api : mockApiDocs) {
            // 验证API基本信息
            if (api.getName() == null || api.getName().trim().isEmpty()) {
                errors.add("API " + api.getPath() + " 缺少名称");
            }
            
            if (api.getDescription() == null || api.getDescription().trim().isEmpty()) {
                warnings.add("API " + api.getPath() + " 缺少描述");
            }
            
            // 验证参数信息
            if (api.getParameters() != null) {
                for (ApiDocInfo.ParameterInfo param : api.getParameters()) {
                    if (param.getName() == null || param.getName().trim().isEmpty()) {
                        errors.add("API " + api.getPath() + " 存在无名称的参数");
                    }
                }
            }
        }
        
        validation.put("isValid", errors.isEmpty());
        validation.put("errors", errors);
        validation.put("warnings", warnings);
        validation.put("validationTime", LocalDateTime.now());
        
        return validation;
    }

    @Override
    public List<Map<String, Object>> getGroups() {
        Map<String, Long> groupCounts = mockApiDocs.stream()
                .collect(Collectors.groupingBy(ApiDocInfo::getGroup, Collectors.counting()));
        
        return groupCounts.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> group = new HashMap<>();
                    group.put("name", entry.getKey());
                    group.put("count", entry.getValue());
                    return group;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getTags() {
        Map<String, Long> tagCounts = new HashMap<>();
        
        for (ApiDocInfo api : mockApiDocs) {
            if (api.getTags() != null) {
                for (String tag : api.getTags()) {
                    tagCounts.merge(tag, 1L, Long::sum);
                }
            }
        }
        
        return tagCounts.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> tag = new HashMap<>();
                    tag.put("name", entry.getKey());
                    tag.put("count", entry.getValue());
                    return tag;
                })
                .collect(Collectors.toList());
    }

    @Override
    public void refreshCache() {
        docCache.clear();
        System.out.println("API文档缓存已刷新");
    }

    /**
     * 初始化模拟数据
     */
    private List<ApiDocInfo> initMockData() {
        List<ApiDocInfo> docs = new ArrayList<>();
        
        // 用户管理API
        docs.add(ApiDocInfo.builder()
                .path("/api/user/list")
                .method("GET")
                .name("获取用户列表")
                .description("分页获取用户列表")
                .group("user")
                .tags(List.of("用户管理", "查询"))
                .requireAuth(true)
                .permissions(List.of("user:read"))
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build());
                
        docs.add(ApiDocInfo.builder()
                .path("/api/user/create")
                .method("POST")
                .name("创建用户")
                .description("创建新用户")
                .group("user")
                .tags(List.of("用户管理", "创建"))
                .requireAuth(true)
                .permissions(List.of("user:create"))
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build());
        
        // 系统管理API
        docs.add(ApiDocInfo.builder()
                .path("/api/system/config")
                .method("GET")
                .name("获取系统配置")
                .description("获取系统配置信息")
                .group("system")
                .tags(List.of("系统管理", "配置"))
                .requireAuth(true)
                .permissions(List.of("system:config:read"))
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build());
                
        docs.add(ApiDocInfo.builder()
                .path("/api/audit/logs")
                .method("GET")
                .name("获取审计日志")
                .description("分页获取审计日志")
                .group("audit")
                .tags(List.of("审计日志", "查询"))
                .requireAuth(true)
                .permissions(List.of("audit:read"))
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build());
        
        return docs;
    }
}