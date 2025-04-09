package com.zb.kl.kldtmetadata.metadata.annotations;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * AI工具服务
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@KLModel
public @interface KLAiTools {

    @AliasFor(annotation = KLModel.class)
    String value() default "";
    @AliasFor(annotation = KLModel.class)
    String code() default "";
    @AliasFor(annotation = KLModel.class)
    String name() default "";
    @AliasFor(annotation = KLModel.class)
    String description() default "";
}
