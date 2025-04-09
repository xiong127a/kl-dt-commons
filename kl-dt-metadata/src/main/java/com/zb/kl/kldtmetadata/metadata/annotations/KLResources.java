package com.zb.kl.kldtmetadata.metadata.annotations;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@KLModel
public @interface KLResources {

    @AliasFor(annotation = KLModel.class)
    String value() default "";
    @AliasFor(annotation = KLModel.class)
    String code() default "";
    @AliasFor(annotation = KLModel.class)
    String name() default "";
    @AliasFor(annotation = KLModel.class)
    String description() default "";
}
