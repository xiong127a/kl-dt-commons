
package com.zb.kl.kldtcommons.jdbckl.plugin;

import com.zb.kl.kldtcommons.jdbckl.Order;

/**
 * 插件
 * @author wyt
 */
public interface Plugin extends Order {

  /**
   * 程序启动
   */
  default void start() {
  }

  /**
   * 程序停止
   */
  default void stop() {
  }

}
