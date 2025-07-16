package com.zb.kl.kldtmetadata.metadata.annotations;

import com.zb.kl.kldtmetadata.types.CategoryType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLServiceDefinition {

    String code();

    String name();

    String description() default "";

    String category() default CategoryType.UNKNOWN;

    //boolean isPrivate() default false;

    boolean isLocalOnly() default false;

    //boolean isDefinitionOnly() default false;

    //boolean isAllowOverride() default false;

    //boolean isOpen() default false;

    String[] extraInfos() default {};
}

