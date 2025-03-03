package com.zb.kl.kldtmetadata.types.relation;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 引用节点
 *
 * @author qianyue
 * @since 2024-03-08
 */
public class ReferenceNode extends RNode {

    /**
     * 继承链（模型类型是孪生体时使用）
     */
    private String inheritanceChain;

    /**
     * 引用区，此模型节点包含其它模型节点引用
     */
    private ConcurrentMap<String, RelationNode> refers = new ConcurrentHashMap<>();

    /**
     * 被引用区，此模型节点被其它模型节点引用
     */
    private ConcurrentMap<String, RelationNode> beRefers = new ConcurrentHashMap<>();

    public String getInheritanceChain() {
        return inheritanceChain;
    }

    public void setInheritanceChain(String inheritanceChain) {
        this.inheritanceChain = inheritanceChain;
    }

    public ConcurrentMap<String, RelationNode> getRefers() {
        return refers;
    }

    public void setRefers(ConcurrentMap<String, RelationNode> refers) {
        this.refers = refers;
    }

    public ConcurrentMap<String, RelationNode> getBeRefers() {
        return beRefers;
    }

    public void setBeRefers(ConcurrentMap<String, RelationNode> beRefers) {
        this.beRefers = beRefers;
    }
}
