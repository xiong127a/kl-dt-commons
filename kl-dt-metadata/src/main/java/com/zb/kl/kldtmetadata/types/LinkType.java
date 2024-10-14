package com.zb.kl.kldtmetadata.types;

/**
 * 关系连接类型
 *
 * @author qianyue
 * @since 2024-10-14
 */
public enum LinkType {

    /**
     * 未知
     */
    UNKNOWN,

    /**
     * 一对一，1-1
     */
    O2O,

    /**
     * 一对多，1-M
     */
    O2M,

    /**
     * 多对一，M-1
     */
    M2O,

    /**
     * 多对多，M-M
     */
    M2M
}
