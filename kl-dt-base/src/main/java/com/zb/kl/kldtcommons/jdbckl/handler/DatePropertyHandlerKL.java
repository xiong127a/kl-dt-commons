package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.Date;
import java.sql.Time;

/**
 * date 类型转换
 *
 * @author wyt
 */
public class DatePropertyHandlerKL implements PropertyHandler {

  @Override
  public boolean supported(Class<?> type, Object value) {
    if (!(value instanceof java.util.Date)) {
      return false;
    }
    return type == Date.class || type == Time.class;
  }

  @Override
  public Object cast(Class<?> type, Object value) {
    java.util.Date date = (java.util.Date) value;
    if (type == Date.class) {
      value = new Date(date.getTime());
    } else if (type == Time.class) {
      value = new Time(date.getTime());
    }
    return value;
  }
}
