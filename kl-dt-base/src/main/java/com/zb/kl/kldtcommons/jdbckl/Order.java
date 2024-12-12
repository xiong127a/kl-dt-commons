package com.zb.kl.kldtcommons.jdbckl;

/**
 * order
 * @author wyt
 */
public interface Order extends Comparable<Order> {

  /**
   * 优先级
   * <br>
   * 越小优先级越高
   *
   * @return order
   */
  default int order() {
    return 0;
  }

  /**
   * 使用order进行比较
   *
   * @param o compareTo
   * @return result
   */
  @Override
  default int compareTo(Order o) {
    return Integer.compare(order(), o.order());
  }
}
