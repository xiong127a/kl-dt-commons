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

    /**
     * 这些废弃的属性用extraInfos代替，暂不移除
     */
    //@Deprecated
    //boolean isPrivate() default false;

    @Deprecated
    boolean isLocalOnly() default false;

    //@Deprecated
    //boolean isDefinitionOnly() default false;

    @Deprecated
    boolean isAllowOverride() default false;

    //boolean isOpen() default false;

    String[] extraInfos() default {};
}

