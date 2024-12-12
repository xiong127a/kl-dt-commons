package com.zb.kl.kldtcommons.jdbckl.record;

import java.lang.annotation.*;

/**
 * 列
 *
 * @author wyt
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Column {

  /**
   * 列名
   *
   * @return 列名
   */
  String value() default "";

  /**
   * 是否主键
   *
   * @return true为主键
   */
  boolean pk() default false;
}
