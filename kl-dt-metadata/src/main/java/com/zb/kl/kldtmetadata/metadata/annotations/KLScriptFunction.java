package com.zb.kl.kldtmetadata.metadata.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLScriptFunction {

    String description() default "";

    KLScriptFunctionParameter[] parameters() default {};

    KLScriptFunctionResult result();

}

