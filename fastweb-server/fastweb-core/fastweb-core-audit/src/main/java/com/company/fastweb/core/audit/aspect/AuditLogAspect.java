package com.company.fastweb.core.audit.aspect;

import com.company.fastweb.core.audit.annotation.AuditLog;
import com.company.fastweb.core.audit.model.OperationResult;
import com.company.fastweb.core.audit.service.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 审计日志切面
 *
 * @author FastWeb
 */
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditService auditService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Around("@annotation(com.company.fastweb.core.audit.annotation.AuditLog) || " +
            "@within(com.company.fastweb.core.audit.annotation.AuditLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 获取审计注解
        AuditLog auditAnnotation = AnnotationUtils.findAnnotation(method, AuditLog.class);
        if (auditAnnotation == null) {
            auditAnnotation = AnnotationUtils.findAnnotation(method.getDeclaringClass(), AuditLog.class);
        }
        
        if (auditAnnotation == null) {
            return joinPoint.proceed();
        }

        // 构建审计日志
        com.company.fastweb.core.audit.model.AuditLog auditLog = buildAuditLog(joinPoint, auditAnnotation);
        
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;
        
        try {
            // 执行方法
            result = joinPoint.proceed();
            
            // 记录成功信息
            auditLog.setResult(OperationResult.SUCCESS);
            auditLog.setDuration(System.currentTimeMillis() - startTime);
            
            // 记录响应数据
            if (auditAnnotation.includeResponse() && result != null) {
                try {
                    auditLog.setResponseData(objectMapper.writeValueAsString(result));
                } catch (Exception e) {
                    auditLog.setResponseData("响应数据序列化失败: " + e.getMessage());
                }
            }
            
        } catch (Exception e) {
            exception = e;
            
            // 记录异常信息
            auditLog.setResult(OperationResult.ERROR);
            auditLog.setDuration(System.currentTimeMillis() - startTime);
            
            if (auditAnnotation.includeException()) {
                auditLog.setErrorMessage(e.getMessage());
                auditLog.setStackTrace(getStackTrace(e));
            }
            
            throw e;
        } finally {
            // 异步保存审计日志
            if (auditAnnotation.async()) {
                auditService.saveAuditLogAsync(auditLog);
            } else {
                auditService.saveAuditLog(auditLog);
            }
        }
        
        return result;
    }

    /**
     * 构建审计日志对象
     */
    private com.company.fastweb.core.audit.model.AuditLog buildAuditLog(ProceedingJoinPoint joinPoint, AuditLog annotation) {
        com.company.fastweb.core.audit.model.AuditLog auditLog = new com.company.fastweb.core.audit.model.AuditLog();
        
        // 基本信息
        auditLog.setLogId(UUID.randomUUID().toString());
        auditLog.setOperationType(annotation.value());
        auditLog.setModule(annotation.module());
        auditLog.setFunction(annotation.function());
        auditLog.setDescription(annotation.description());
        auditLog.setOperationTime(LocalDateTime.now());
        
        // 获取HTTP请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            
            auditLog.setRequestUrl(request.getRequestURL().toString());
            auditLog.setRequestMethod(request.getMethod());
            auditLog.setClientIp(getClientIp(request));
            auditLog.setUserAgent(request.getHeader("User-Agent"));
            
            // 记录请求参数
            if (annotation.includeParams()) {
                auditLog.setRequestParams(getRequestParams(joinPoint, annotation.excludeParams()));
            }
            
            // 记录请求头
            Map<String, String> headers = new HashMap<>();
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                if (!isSensitiveHeader(headerName)) {
                    headers.put(headerName, request.getHeader(headerName));
                }
            }
            auditLog.setRequestHeaders(headers);
        }
        
        // 获取当前用户信息（这里需要根据实际的用户上下文获取）
        // String currentUserId = getCurrentUserId();
        // String currentUsername = getCurrentUsername();
        // auditLog.setUserId(currentUserId);
        // auditLog.setUsername(currentUsername);
        
        return auditLog;
    }

    /**
     * 获取请求参数
     */
    private String getRequestParams(ProceedingJoinPoint joinPoint, String[] excludeParams) {
        try {
            Object[] args = joinPoint.getArgs();
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = signature.getParameterNames();
            
            Map<String, Object> params = new HashMap<>();
            for (int i = 0; i < paramNames.length && i < args.length; i++) {
                String paramName = paramNames[i];
                if (!Arrays.asList(excludeParams).contains(paramName)) {
                    params.put(paramName, args[i]);
                }
            }
            
            return objectMapper.writeValueAsString(params);
        } catch (Exception e) {
            return "参数序列化失败: " + e.getMessage();
        }
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 检查是否为敏感请求头
     */
    private boolean isSensitiveHeader(String headerName) {
        String lowerName = headerName.toLowerCase();
        return lowerName.contains("token") || 
               lowerName.contains("authorization") || 
               lowerName.contains("password") ||
               lowerName.contains("secret");
    }

    /**
     * 获取异常堆栈信息
     */
    private String getStackTrace(Exception e) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }
}