package com.zb.kl.kldtcommons.jdbckl.config;

import java.lang.annotation.*;

/**
 * 在属性上标记获取配置文件中值
 *
 * @author wyt
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Value {

  /**
   * 表达式，例如：${attrs.key}
   *
   * @return 表达式
   */
  String value();
}
