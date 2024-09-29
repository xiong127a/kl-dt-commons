package com.zb.kl.kldtcommons.common.attr;

import java.util.Map;

/**
 * @Author: wyt
 * @CreateTime: 2024-09-29  10:14
 * @Description: 动态属性
 */
public interface AttrDynamic {
    /**
     * 获取动态成员属性map
     *
     * @return 动态成员属性map
     */
    Map<String, Object> getAttr();

    /**
     * 获取动态成员属性
     *
     * @param attrName 属性名
     * @param <T>      t
     * @return val
     */
    default <T> T getAttr(String attrName) {
        Map<String, Object> map = getAttr();
        return (T) map.get(attrName);
    }
}
