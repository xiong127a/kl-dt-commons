package com.zb.kl.kldtmetadata.metadata.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * AI工具定义
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLAiToolDefinition {

    String code();

    String name();

    String description() default "";

    boolean isLocalOnly() default false;

    String[] extraInfos() default {};
}

