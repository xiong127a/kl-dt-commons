package com.zb.kl.kldtmetadata.metadata.annotations;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author: guo hao
 * @date: 2024/2/2 11:24
 * @description: digital system annotation
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@KLModel
public @interface KLDigitalSystem {

    @AliasFor(annotation = KLModel.class)
    String value() default "";
    @AliasFor(annotation = KLModel.class)
    String code() default "";
    @AliasFor(annotation = KLModel.class)
    String name() default "";
    @AliasFor(annotation = KLModel.class)
    String description() default "";

}
