package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 模型关系定义
 *
 * @author qianyue
 * @since 2024-03-11
 */
@Setter
@Getter
public class RelationshipDefinition extends BaseObject implements ISourceObject, Serializable {

    /**
     * 模型id
     */
    private String modelId;

    /**
     * 模型code
     */
    private String modelCode;

    /**
     * 模型名字
     */
    private String modelName;

    /**
     * 模型类型
     */
    private ModelType modelType;

    /**
     * 连接类型（1-1、1-M、M-1、M-M）
     */
    private LinkType linkType = LinkType.UNKNOWN;

    /**
     * 可见性（0-隐藏、1-突出）
     */
    private Boolean visible;

    /**
     * 关系类型
     */
    private RelationshipType relationshipType = RelationshipType.UNKNOWN;

    /**
     * 来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）
     */
    private String sourceType;

    /**
     * 来源模型code（关联model_information表code），可能会有内置模型code
     */
    private String sourceCode;

    /**
     * 成员类型
     */
    private MemberType memberType;

    /**
     * 成员名字
     */
    private String memberName;

    @Override
    public String getSourceType() {
        return sourceType;
    }

    @Override
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    @Override
    public String getSourceCode() {
        return sourceCode;
    }

    @Override
    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }
}
