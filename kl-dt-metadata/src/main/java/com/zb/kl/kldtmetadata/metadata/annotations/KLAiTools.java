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
public @interface KLAiTools {

    @AliasFor("code")
    String value() default "";
    @AliasFor("value")
    String code() default "";
    String name() default "";
    String description() default "";
}
