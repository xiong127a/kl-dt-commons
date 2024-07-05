package com.zb.kl.kldmetadata.metadata.annotations;

import com.zb.kl.kldmetadata.types.DataType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 *
 *
 * @author wangxy
 * @since 2024-04-24
 */
@Target(ElementType.ANNOTATION_TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLScriptFunctionParameter {

    String name();

    DataType dataType();

    String description() default "";
}
