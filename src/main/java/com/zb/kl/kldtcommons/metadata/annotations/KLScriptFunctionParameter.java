package com.zb.kl.kldtcommons.metadata.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


import com.zb.kl.kldtcommons.types.DataType;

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
