package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.MemberType;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.RelationshipType;

/**
 * 模型关系定义
 *
 * @author qianyue
 * @since 2024-03-11
 */
public class RelationshipDefinition {

    /**
     * 模型id
     */
    private String modelId;

    /**
     * 模型名字
     */
    private String modelName;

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


}
