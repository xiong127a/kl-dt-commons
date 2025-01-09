package com.zb.kl.kldtcommons.jdbckl.convert;


import java.util.HashSet;
import java.util.Set;

/**
 * 类型转换器
 *
 * @param <S> 泛型类
 * @param <T> 泛型类
 * @author wyt
 */
public interface Converter<S, T> {


  /**
   * 类型转换
   *
   * @param source 源
   * @return 转换类
   */
  T convert(S source);

  /**
   * 获取类型对
   *
   * @return 类型对
   */
  default ConverterTypePair pair() {
    return null;
  }

  /**
   * 获取类型对
   *
   * @return 类型对集合
   */
  default Set<ConverterTypePair> pairs() {
    Set<ConverterTypePair> pairs = new HashSet<>(1, 1f);
    if (pair() != null) {
      pairs.add(pair());
    }
    return pairs;
  }
}
