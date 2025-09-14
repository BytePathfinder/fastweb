package com.company.fastweb.core.doc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * API文档配置属性
 *
 * @author FastWeb
 */
@ConfigurationProperties(prefix = "fastweb.doc")
public class DocProperties {

    /**
     * 是否启用API文档
     */
    private boolean enabled = true;

    /**
     * 文档标题
     */
    private String title = "FastWeb API文档";

    /**
     * 文档描述
     */
    private String description = "FastWeb企业级开发框架API文档";

    /**
     * 文档版本
     */
    private String version = "1.0.0";

    /**
     * 作者信息
     */
    private String author = "FastWeb Team";

    /**
     * 联系邮箱
     */
    private String email = "admin@fastweb.com";

    /**
     * 服务地址
     */
    private String serverUrl = "http://localhost:8080";

    /**
     * 许可证
     */
    private String license = "Apache 2.0";

    /**
     * 许可证URL
     */
    private String licenseUrl = "https://www.apache.org/licenses/LICENSE-2.0";

    /**
     * 扫描的包路径
     */
    private List<String> basePackages = new ArrayList<>(List.of("com.company.fastweb"));

    /**
     * 排除的路径
     */
    private List<String> excludePaths = new ArrayList<>(List.of(
            "/error", "/actuator/**", "/swagger-ui/**", "/v3/api-docs/**"
    ));

    /**
     * 分组配置
     */
    private List<GroupConfig> groups = new ArrayList<>();

    /**
     * 安全配置
     */
    private SecurityConfig security = new SecurityConfig();

    /**
     * 分组配置
     */
    public static class GroupConfig {
        /**
         * 分组名称
         */
        private String name;

        /**
         * 分组路径
         */
        private String pathsToMatch;

        /**
         * 包路径
         */
        private String packagesToScan;

        // Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPathsToMatch() {
            return pathsToMatch;
        }

        public void setPathsToMatch(String pathsToMatch) {
            this.pathsToMatch = pathsToMatch;
        }

        public String getPackagesToScan() {
            return packagesToScan;
        }

        public void setPackagesToScan(String packagesToScan) {
            this.packagesToScan = packagesToScan;
        }
    }

    /**
     * 安全配置
     */
    public static class SecurityConfig {
        /**
         * 是否启用安全认证
         */
        private boolean enabled = false;

        /**
         * 认证类型
         */
        private String type = "Bearer";

        /**
         * Token名称
         */
        private String tokenName = "Authorization";

        /**
         * Token前缀
         */
        private String tokenPrefix = "Bearer ";

        // Getters and Setters
        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getTokenName() {
            return tokenName;
        }

        public void setTokenName(String tokenName) {
            this.tokenName = tokenName;
        }

        public String getTokenPrefix() {
            return tokenPrefix;
        }

        public void setTokenPrefix(String tokenPrefix) {
            this.tokenPrefix = tokenPrefix;
        }
    }

    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getLicense() {
        return license;
    }

    public void setLicense(String license) {
        this.license = license;
    }

    public String getLicenseUrl() {
        return licenseUrl;
    }

    public void setLicenseUrl(String licenseUrl) {
        this.licenseUrl = licenseUrl;
    }

    public List<String> getBasePackages() {
        return basePackages;
    }

    public void setBasePackages(List<String> basePackages) {
        this.basePackages = basePackages;
    }

    public List<String> getExcludePaths() {
        return excludePaths;
    }

    public void setExcludePaths(List<String> excludePaths) {
        this.excludePaths = excludePaths;
    }

    public List<GroupConfig> getGroups() {
        return groups;
    }

    public void setGroups(List<GroupConfig> groups) {
        this.groups = groups;
    }

    public SecurityConfig getSecurity() {
        return security;
    }

    public void setSecurity(SecurityConfig security) {
        this.security = security;
    }
}