package com.zb.kl.kldtmetadata.types.relation;

import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.RelationshipType;

/**
 * 关系节点
 *
 * @author qianyue
 * @since 2024-03-08
 */
public class RelationNode extends RNode {

    /**
     * 关系类型
     */
    private RelationshipType relationshipType;

    /**
     * 数字模型类型
     */
    private String aspectType;

    /**
     * 此关系节点对应的模型是否已发布
     */
    private boolean release;

    private String sourceType;
    private String sourceCode;

    public RelationshipType getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(RelationshipType relationshipType) {
        this.relationshipType = relationshipType;
    }

    public boolean isRelease() {
        return release;
    }

    public void setRelease(boolean release) {
        this.release = release;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String getAspectType() {
        return aspectType;
    }

    public void setAspectType(String aspectType) {
        this.aspectType = aspectType;
    }
}
