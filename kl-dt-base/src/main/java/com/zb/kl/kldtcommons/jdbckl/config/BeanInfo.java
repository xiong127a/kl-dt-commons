package com.zb.kl.kldtcommons.jdbckl.config;

import com.zb.kl.kldtcommons.jdbckl.Order;
import com.zb.kl.kldtcommons.jdbckl.util.ClassUtils;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * bean info
 *
 * @author wyt
 */
@Getter
@ToString
@EqualsAndHashCode
public class BeanInfo implements Order {

  private final String name;
  private final Object bean;
  private final int order;
  private final Class<?> type;

  public BeanInfo(String name, Object bean, int order) {
    this.name = name;
    this.bean = bean;
    this.order = order;
    this.type = ClassUtils.getActualClass(bean.getClass());
  }

  @Override
  public int order() {
    return order;
  }
}
