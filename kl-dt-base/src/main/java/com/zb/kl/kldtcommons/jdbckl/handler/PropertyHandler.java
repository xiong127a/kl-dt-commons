package com.zb.kl.kldtcommons.jdbckl.handler;

/**
 * 属性转换处理
 *
 * @author wyt
 */
public interface PropertyHandler {

  /**
   * 是否支持该类型处理
   *
   * @param type type
   * @param value value
   * @return true is supported
   */
  boolean supported(Class<?> type, Object value);

  /**
   * 类型转换
   *
   * @param type type
   * @param value value
   * @return 数据
   */
  Object cast(Class<?> type, Object value);
}
