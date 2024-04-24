package com.zb.kl.kldtcommons.parser.annotations;

import com.zb.kl.kldtcommons.parser.configurations.BuiltinModelConfiguration;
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
@Import({BuiltinModelConfiguration.class})
public @interface EnableBuiltinModel {
}
