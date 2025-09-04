package com.zb.kl.kldtmetadata.metadata.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.ANNOTATION_TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLDataSchemaDefinition {
    String code();
    String name();

    String description() default "";

    //String category() default "";

    //String dataType();

    String[] extraInfos() default {};

    KLFieldDefinition[] attributes() default {};
}
