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

    String name();

    String description() default "";

    EventType eventType() default EventType.UNKNOWN;

    KLFieldDefinition[] fields() default {};

    String[] extraInfos() default {};
}
