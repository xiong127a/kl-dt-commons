package com.zb.kl.kldtcommons.jdbckl.config;

import java.lang.annotation.*;

/**
 * 配置注解，用于添加前缀
 *
 * @author wyt
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValueConfig {

  /**
   * 配置属性的前缀
   *
   * @return prefix
   */
  String value() default "";

}
