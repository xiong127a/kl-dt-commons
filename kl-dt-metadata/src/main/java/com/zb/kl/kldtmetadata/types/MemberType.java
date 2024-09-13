package com.zb.kl.kldtmetadata.types;

import javax.management.relation.Relation;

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
    Field,

    /**
     * 关系
     */
    Relation,

    /**
     * 孪生体
     */
    DigitalTwin,

    /**
     * 孪生体实体
     */
    Entity
}
