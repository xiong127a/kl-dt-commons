package com.zb.kl.kldtcommons.types;

/**
 * 成员类型
 *
 * @author qianyue
 * @since 2024-03-11
 */
public enum  MemberType {
    /**
     * 未知
     */
    UNKNOWN,

    /**
     * 属性
     */
    PROPERTY,

    /**
     * 服务
     */
    SERVICE,

    /**
     * 事件
     */
    EVENT,

    /**
     * 订阅
     */
    SUBSCRIBE,

    /**
     * 参数，包含返回值
     */
    FIELD
}
