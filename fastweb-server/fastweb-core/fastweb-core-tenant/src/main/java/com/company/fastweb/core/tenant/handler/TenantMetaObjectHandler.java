package com.company.fastweb.core.tenant.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.company.fastweb.core.tenant.context.TenantContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 租户元数据处理器
 * 自动填充租户ID字段
 *
 * @author FastWeb
 */
@Slf4j
@Component
public class TenantMetaObjectHandler implements MetaObjectHandler {

    private static final String TENANT_ID_FIELD = "tenantId";

    @Override
    public void insertFill(MetaObject metaObject) {
        String tenantId = TenantContextHolder.getTenantId();
        if (StringUtils.hasText(tenantId) && 
            metaObject.hasSetter(TENANT_ID_FIELD) && 
            metaObject.getValue(TENANT_ID_FIELD) == null) {
            
            this.strictInsertFill(metaObject, TENANT_ID_FIELD, String.class, tenantId);
            log.debug("Auto fill tenant id: {} for insert", tenantId);
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        String tenantId = TenantContextHolder.getTenantId();
        if (StringUtils.hasText(tenantId) && 
            metaObject.hasSetter(TENANT_ID_FIELD) && 
            metaObject.getValue(TENANT_ID_FIELD) == null) {
            
            this.strictUpdateFill(metaObject, TENANT_ID_FIELD, String.class, tenantId);
            log.debug("Auto fill tenant id: {} for update", tenantId);
        }
    }
}