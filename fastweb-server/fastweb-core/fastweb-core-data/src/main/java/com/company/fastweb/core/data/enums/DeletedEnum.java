package com.company.fastweb.core.data.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 逻辑删除枚举
 * 实现MyBatis-Plus的IEnum接口，支持数据库映射
 *
 * @author FastWeb
 */
@Getter
@AllArgsConstructor
public enum DeletedEnum implements IEnum<Integer> {

    /**
     * 未删除
     */
    NOT_DELETED(0, "未删除"),

    /**
     * 已删除
     */
    DELETED(1, "已删除");

    private final Integer value;
    private final String label;

    @Override
    public Integer getValue() {
        return this.value;
    }

    /**
     * 根据值获取枚举
     */
    public static DeletedEnum valueOf(Integer value) {
        if (value == null) {
            return null;
        }
        for (DeletedEnum deleted : values()) {
            if (deleted.getValue().equals(value)) {
                return deleted;
            }
        }
        throw new IllegalArgumentException("Invalid DeletedEnum value: " + value);
    }

    /**
     * 判断是否已删除
     */
    public boolean isDeleted() {
        return this == DELETED;
    }

    /**
     * 判断是否未删除
     */
    public boolean isNotDeleted() {
        return this == NOT_DELETED;
    }
}