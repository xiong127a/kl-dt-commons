package com.zb.kl.kldtmetadata.metadata.annotations;


import com.zb.kl.kldtmetadata.types.*;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.ANNOTATION_TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLRelationDefinition {

    String id();
    /**
     * 关系code
     */
    String code();
    /**
     * 关系名称
     */
    String name();
    String description() default "孪生体（属于）组织";
    /**
     * 关系类型
     */
    LinkType linkType() default LinkType.O2M;
    /**
     * 关联的孪生体id
     */
    String modelId();
    /**
     * 关联的孪生体code
     */
    String modelCode();
    /**
     * 关联的孪生体name
     */
    String modelName();
    /**
     * 关联的孪生体类型
     */
    ModelType modelType() default ModelType.DigitalTwin;
    String memberName();
    MemberType memberType() default MemberType.Relation;
    RelationshipType relationshipType() default RelationshipType.ASSOCIATION;
    /**
     * 源孪生体Code
     */
    String sourceCode() default "DigitalTwin";
    /**
     * 默认为内置关系
     */
    OriginType sourceType() default OriginType.Builtin;
}
