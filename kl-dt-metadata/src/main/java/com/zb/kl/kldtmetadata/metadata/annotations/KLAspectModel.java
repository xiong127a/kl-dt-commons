package com.zb.kl.kldtmetadata.metadata.annotations;

import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.OriginType;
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
@KLModel
public @interface KLAspectModel {

    @AliasFor(annotation = KLModel.class)
    String id() default "";
    @AliasFor(annotation = KLModel.class, attribute = "value")
    String value() default "";
    @AliasFor(annotation = KLModel.class, attribute = "code")
    String code() default "";
    @AliasFor(annotation = KLModel.class)
    String name() default "";
    @AliasFor(annotation = KLModel.class)
    String description() default "";

    AspectType category() default AspectType.GENERAL;

    OriginType originType() default OriginType.Builtin;

    KLFieldDefinitions properties() default @KLFieldDefinitions(fields = {});
}
