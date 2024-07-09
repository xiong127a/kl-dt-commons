package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.MemberType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.RelationshipType;

import java.io.Serializable;

/**
 * 模型关系定义
 *
 * @author qianyue
 * @since 2024-03-11
 */
public class RelationshipDefinition implements Serializable {

    /**
     * 模型id
     */
    private String modelId;

    /**
     * 模型名字
     */
    private String modelCode;

    /**
     * 模型类型
     */
    private ModelType modelType;

    /**
     * 关系类型
     */
    private RelationshipType relationshipType;

    /**
     * 成员类型
     */
    private MemberType memberType;

    /**
     * 成员名字
     */
    private String memberName;

    public String getModelId() {
        return modelId;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public String getModelCode() {
        return modelCode;
    }

    public void setModelCode(String modelCode) {
        this.modelCode = modelCode;
    }

    public ModelType getModelType() {
        return modelType;
    }

    public void setModelType(ModelType modelType) {
        this.modelType = modelType;
    }

    public RelationshipType getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(RelationshipType relationshipType) {
        this.relationshipType = relationshipType;
    }

    public MemberType getMemberType() {
        return memberType;
    }

    public void setMemberType(MemberType memberType) {
        this.memberType = memberType;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }
}
