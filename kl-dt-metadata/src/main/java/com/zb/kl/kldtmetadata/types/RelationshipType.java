package com.zb.kl.kldtmetadata.types;

/**
 * 引用类型
 * <p>
 * 未知、继承、依赖、实现、关联、聚合、组合
 * </p>
 *
 *
 * @author qianyue
 * @since 2024-03-08
 */
public enum RelationshipType {
    /**
     * 未知
     */
    UNKNOWN,

    /**
     * 继承
     */
    GENERALIZATION,

    /**
     * 依赖
     */
    DEPENDENCY,

    /**
     * 实现
     */
    REALIZATION,

    /**
     * 关联
     */
    ASSOCIATION,

    /**
     * 聚合
     */
    AGGREGATION,

    /**
     * 组合
     */
    COMPOSITION
}
