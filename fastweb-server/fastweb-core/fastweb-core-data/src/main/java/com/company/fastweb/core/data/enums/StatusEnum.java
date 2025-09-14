package com.company.fastweb.core.data.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用状态枚举
 * 实现MyBatis-Plus的IEnum接口，支持数据库映射
 *
 * @author FastWeb
 */
@Getter
@AllArgsConstructor
public enum StatusEnum implements IEnum<Integer> {

    /**
     * 禁用
     */
    DISABLED(0, "禁用"),

    /**
     * 启用
     */
    ENABLED(1, "启用");

    private final Integer value;
    private final String label;

    @Override
    public Integer getValue() {
        return this.value;
    }

    /**
     * 根据值获取枚举
     */
    public static StatusEnum valueOf(Integer value) {
        if (value == null) {
            return null;
        }
        for (StatusEnum status : values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid StatusEnum value: " + value);
    }

    /**
     * 判断是否启用
     */
    public boolean isEnabled() {
        return this == ENABLED;
    }

    /**
     * 判断是否禁用
     */
    public boolean isDisabled() {
        return this == DISABLED;
    }
}