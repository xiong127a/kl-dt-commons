package com.zb.kl.kldtmetadata.metadata.annotations;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 孪生体
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@KLModel
public @interface KLDigitalTwin {

    @AliasFor(annotation = KLModel.class)
    String id() default "";
    @AliasFor(annotation = KLModel.class, attribute = "value")
    String value() default "";
    @AliasFor(annotation = KLModel.class, attribute = "code")
    String code() default "";
    @AliasFor(annotation = KLModel.class)
    String name() default "";
    @AliasFor(annotation = KLModel.class)
    String description() default "";
    boolean disable() default false;
}
