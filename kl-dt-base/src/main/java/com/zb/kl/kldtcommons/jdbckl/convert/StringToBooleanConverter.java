package com.zb.kl.kldtcommons.jdbckl.convert;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * String - Boolean 转换器
 * <br>
 * 注意: null和空字符串被解析为false
 *
 * @author wyt
 */
public class StringToBooleanConverter implements Converter<String, Boolean> {

  /**
   * 表示true的字符值
   */
  private static final List<String> TRUE_VALUES = Arrays.asList("true", "on", "yes", "1");

  /**
   * 表示false的字符值
   */
  private static final List<String> FALSE_VALUES = Arrays.asList("false", "off", "no", "0");


  @Override
  public Boolean convert(String source) {

    String value = source;
    if (value == null || value.trim().isEmpty()) {
      return Boolean.FALSE;
    }

    value = value.toLowerCase();

    if (TRUE_VALUES.contains(value)) {
      return Boolean.TRUE;
    } else if (FALSE_VALUES.contains(value)) {
      return Boolean.FALSE;
    } else {
      throw new RuntimeException("Invalid boolean value '" + source + "'");
    }
  }

  @Override
  public Set<ConverterTypePair> pairs() {
    Set<ConverterTypePair> pairs = new HashSet<>(2, 1f);
    pairs.add(ConverterTypePair.create(String.class, boolean.class));
    pairs.add(ConverterTypePair.create(String.class, Boolean.class));
    return pairs;
  }
}
