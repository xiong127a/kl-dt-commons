package com.zb.kl.kldtmetadata.types;

/**
 * 事件类型
 *
 * @author qianyue
 * @since 2024-04-15
 */
public enum EventType {

    /**
     * 未知事件
     */
    UNKNOWN,

    /**
     * 内置事件
     */
    BUILTIN,

    /**
     * 用户自定义事件
     */
    USER_DEF,

    /**
     * 告警事件
     */
    ALERT,

    /**
     * 属性变化事件
     */
    PROPERTY_CHANGE,

    EVENT

}
