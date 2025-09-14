package com.company.fastweb.core.doc.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import java.util.List;

/**
 * API文档自动配置类
 *
 * @author FastWeb
 */
@AutoConfiguration
@ConditionalOnClass(OpenAPI.class)
@ConditionalOnProperty(prefix = "fastweb.doc", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(DocProperties.class)
@ComponentScan("com.company.fastweb.core.doc")
public class DocAutoConfiguration {

    private final DocProperties docProperties;

    public DocAutoConfiguration(DocProperties docProperties) {
        this.docProperties = docProperties;
    }

    /**
     * OpenAPI 配置
     */
    @Bean
    public OpenAPI openAPI() {
        OpenAPI openAPI = new OpenAPI()
                .info(buildInfo())
                .servers(List.of(new Server().url(docProperties.getServerUrl()).description("服务器地址")));

        // 配置安全认证
        if (docProperties.getSecurity().isEnabled()) {
            DocProperties.SecurityConfig security = docProperties.getSecurity();
            
            SecurityScheme securityScheme = new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .in(SecurityScheme.In.HEADER)
                    .name(security.getTokenName());

            openAPI.components(new Components().addSecuritySchemes("bearerAuth", securityScheme))
                    .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
        }

        return openAPI;
    }

    /**
     * 构建API信息
     */
    private Info buildInfo() {
        Contact contact = new Contact()
                .name(docProperties.getAuthor())
                .email(docProperties.getEmail());

        License license = new License()
                .name(docProperties.getLicense())
                .url(docProperties.getLicenseUrl());

        return new Info()
                .title(docProperties.getTitle())
                .description(docProperties.getDescription())
                .version(docProperties.getVersion())
                .contact(contact)
                .license(license);
    }

    /**
     * 默认分组配置
     */
    @Bean
    public GroupedOpenApi defaultApi() {
        return GroupedOpenApi.builder()
                .group("default")
                .pathsToMatch("/api/**")
                .packagesToScan(docProperties.getBasePackages().toArray(new String[0]))
                .build();
    }

    /**
     * 核心模块API分组
     */
    @Bean
    public GroupedOpenApi coreApi() {
        return GroupedOpenApi.builder()
                .group("core")
                .pathsToMatch("/api/core/**", "/api/audit/**", "/api/monitor/**")
                .packagesToScan("com.company.fastweb.core")
                .build();
    }

    /**
     * 业务模块API分组
     */
    @Bean
    public GroupedOpenApi bizApi() {
        return GroupedOpenApi.builder()
                .group("business")
                .pathsToMatch("/api/biz/**", "/api/system/**", "/api/user/**")
                .packagesToScan("com.company.fastweb.biz")
                .build();
    }

    /**
     * 管理模块API分组
     */
    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("admin")
                .pathsToMatch("/api/admin/**", "/api/manage/**")
                .packagesToScan("com.company.fastweb.admin")
                .build();
    }
}