package com.zb.kl.kldtmetadata.metadata.annotations;

import com.zb.kl.kldtmetadata.types.AspectType;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数字模型
 *
 * @author qianyue
 * @since 2024-01-10
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLAspectModel {

    @AliasFor("code")
    String value() default "";
    @AliasFor("value")
    String code() default "";
    String name() default "";
    String description() default "";

    AspectType category() default AspectType.GENERAL;
}
