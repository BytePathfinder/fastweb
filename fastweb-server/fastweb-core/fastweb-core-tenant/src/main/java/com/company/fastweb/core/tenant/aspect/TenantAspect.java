package com.company.fastweb.core.tenant.aspect;

import com.company.fastweb.core.tenant.annotation.Tenant;
import com.company.fastweb.core.tenant.context.TenantContextHolder;
import com.company.fastweb.core.tenant.datasource.TenantDataSourceRouter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;

/**
 * 租户切面
 * 处理@Tenant注解，实现方法级别的租户控制
 *
 * @author FastWeb
 */
@Slf4j
@Aspect
@Component
public class TenantAspect {

    private final TenantDataSourceRouter dataSourceRouter;
    
    public TenantAspect(TenantDataSourceRouter dataSourceRouter) {
        this.dataSourceRouter = dataSourceRouter;
    }

    @Around("@annotation(com.company.fastweb.core.tenant.annotation.Tenant) || " +
            "@within(com.company.fastweb.core.tenant.annotation.Tenant)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 获取方法上的注解，如果没有则获取类上的注解
        Tenant tenantAnnotation = AnnotationUtils.findAnnotation(method, Tenant.class);
        if (tenantAnnotation == null) {
            tenantAnnotation = AnnotationUtils.findAnnotation(method.getDeclaringClass(), Tenant.class);
        }
        
        if (tenantAnnotation == null) {
            return joinPoint.proceed();
        }
        
        // 保存原始上下文
        String originalTenantId = TenantContextHolder.getTenantId();
        boolean contextChanged = false;
        
        try {
            // 处理租户校验
            if (tenantAnnotation.required() && !StringUtils.hasText(originalTenantId)) {
                throw new IllegalStateException("Tenant context is required but not found");
            }
            
            // 处理忽略租户
            if (tenantAnnotation.ignore()) {
                TenantContextHolder.clear();
                dataSourceRouter.clearDataSourceRoute();
                contextChanged = true;
            }
            // 处理指定租户
            else if (StringUtils.hasText(tenantAnnotation.value())) {
                String specifiedTenantId = tenantAnnotation.value();
                TenantContextHolder.setTenantId(specifiedTenantId);
                dataSourceRouter.routeToTenantDataSource(specifiedTenantId);
                contextChanged = true;
            }
            
            return joinPoint.proceed();
            
        } finally {
            // 恢复原始上下文
            if (contextChanged) {
                TenantContextHolder.setTenantId(originalTenantId);
                if (StringUtils.hasText(originalTenantId)) {
                    dataSourceRouter.routeToTenantDataSource(originalTenantId);
                } else {
                    dataSourceRouter.clearDataSourceRoute();
                }
            }
        }
    }
}