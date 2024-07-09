package com.zb.kl.kldtmetadata.types;

/**
 * 成员类型
 *
 * @author qianyue
 * @since 2024-03-11
 */
public enum MemberType {
    /**
     * 未知
     */
    Unknown,

    /**
     * 属性
     */
    Property,

    /**
     * 服务
     */
    Service,

    /**
     * 事件
     */
    Event,

    /**
     * 订阅
     */
    Subscribe,

    /**
     * 参数，包含返回值
     */
    Field
}
