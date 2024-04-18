package com.zb.kl.kldtcommons.metadata.annotations;

import com.zb.kl.kldtcommons.types.EventType;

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

    String name();

    String description() default "";

    EventType eventType() default EventType.UNKNOWN;

    KLFieldDefinition[] fields() default {};

    String[] extraInfos() default {};
}
