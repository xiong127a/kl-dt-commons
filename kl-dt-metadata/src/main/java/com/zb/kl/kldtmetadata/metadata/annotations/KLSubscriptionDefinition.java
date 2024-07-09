package com.zb.kl.kldtmetadata.metadata.annotations;

import com.zb.kl.kldtmetadata.types.ModelType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 订阅定义
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLSubscriptionDefinition {

    String name() default "";

    String description() default "";

    String sourceEntity() default "";

    ModelType sourceType() default ModelType.DigitalSystem;

    String eventName() default "";

    String handler() default "";
}
