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
public @interface KLDigitalTwin {

    @AliasFor("code")
    String value() default "";
    @AliasFor("value")
    String code() default "";
    String name() default "";
    String description() default "";
    boolean disable() default false;
}
