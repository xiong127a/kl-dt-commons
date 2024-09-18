package com.zb.kl.kldtmetadata.metadata.annotations;

import com.zb.kl.kldtmetadata.types.EventCategory;
import com.zb.kl.kldtmetadata.types.EventKind;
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
    EventCategory category() default EventCategory.EVENT;

    /**
     * 事件定义类型，BUILT-IN、USER-DEF
     */
    EventKind kind() default EventKind.BUILT_IN;

    /**
     * 内置事件类型，PROPERTY、RELATION、SERVICE、DIGITALTWIN、ENTITY
     */
    EventType type() default EventType.UNKNOWN;

    KLFieldDefinition[] fields() default {};

    String[] extraInfos() default {};
}
