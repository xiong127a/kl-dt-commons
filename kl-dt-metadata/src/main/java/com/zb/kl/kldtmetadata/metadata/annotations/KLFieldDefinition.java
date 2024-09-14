package com.zb.kl.kldtmetadata.metadata.annotations;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.ANNOTATION_TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLFieldDefinition {

    String code();

    String name() default "";

    String description() default "";

    String category() default "";

    String dataType();

    int ordinal() default 0;

    String[] extraInfos() default {};
}

