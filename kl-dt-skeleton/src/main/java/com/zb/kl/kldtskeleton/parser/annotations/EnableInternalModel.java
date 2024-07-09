package com.zb.kl.kldtskeleton.parser.annotations;

import com.zb.kl.kldtskeleton.parser.configurations.InternalModelConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * 启用内置模型
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Import(InternalModelConfiguration.class)
public @interface EnableInternalModel {
}
