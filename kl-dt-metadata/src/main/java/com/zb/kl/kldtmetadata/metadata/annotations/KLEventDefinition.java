package com.zb.kl.kldtmetadata.metadata.annotations;

import com.zb.kl.kldtmetadata.types.EventType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 事件定义
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLEventDefinition {
    /**
     * 事件定义编码
     */
    String code();
    /**
     * 事件定义名称
     */
    String name();

    /**
     * 描述
     */
    String description() default "";

    /**
     * 事件分类，ALERT、EVENT
     */
    String category() default "EVENT";

    /**
     * 事件定义类型，BUILT-IN、USER-DEF
     */
    String kind();

    /**
     * 内置事件类型，PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY
     */
    String type() default "";

    KLFieldDefinition[] fields() default {};

    String[] extraInfos() default {};
}
