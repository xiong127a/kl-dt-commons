package com.zb.kl.kldtmetadata.metadata.annotations;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface KLModel {
    String id() default "";
    @AliasFor("code")
    String value() default "";
    @AliasFor("value")
    String code() default "";
    String name() default "";
    String description() default "";
}
