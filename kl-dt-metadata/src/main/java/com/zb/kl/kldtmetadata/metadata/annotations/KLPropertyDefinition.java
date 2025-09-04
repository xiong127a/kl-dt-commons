package com.zb.kl.kldtmetadata.metadata.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.ANNOTATION_TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLPropertyDefinition {

    String code();
    String name();

    String description() default "";

    //String category() default "";

    String dataType();

    String[] extraInfos() default {};


    //  boolean isLocal() default false;

    //中文字符串  数据表 / 数据模型
    String aspectType() default "";

    KLDataSchemaDefinition aspect() default @KLDataSchemaDefinition(code = "", name = "");
}

