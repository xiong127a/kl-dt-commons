package com.zb.kl.kldtcommons.utils.tree;    // ========== 公共接口 ==========

import java.util.List;

public interface TreeNodes<T> {
    String getId();

    String getParentId();

    List<T> getChildren();

    void setChildren(List<T> children);
}