package com.zb.kl.kldtcommons.jdbckl.record;


import java.lang.annotation.*;

/**
 * 表
 *
 * @author wyt
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Table {

  /**
   * 表名
   *
   * @return 表名
   */
  String value() default "";
}
