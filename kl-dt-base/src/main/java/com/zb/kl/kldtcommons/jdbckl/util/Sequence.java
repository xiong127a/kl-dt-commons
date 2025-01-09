package com.zb.kl.kldtcommons.jdbckl.util;

/**
 * 序列生成接口
 *
 * @param <T> 泛型
 * @author wyt
 */
public interface Sequence<T> {
  
  /**
   * 生成id
   *
   * @return id
   */
  T nextId();
}
