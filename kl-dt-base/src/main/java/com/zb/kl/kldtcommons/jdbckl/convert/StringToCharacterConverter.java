package com.zb.kl.kldtcommons.jdbckl.convert;


import java.util.HashSet;
import java.util.Set;

/**
 * String - Character转换器
 *
 * @author wyt
 */
public class StringToCharacterConverter implements Converter<String, Character> {

  @Override
  public Character convert(String source) {
    if (source == null || source.isEmpty()) {
      return null;
    }
    if (source.length() > 1) {
      throw new RuntimeException(String.format("Can only convert String[%s] to Character", source));
    }
    return source.charAt(0);
  }

  @Override
  public Set<ConverterTypePair> pairs() {
    Set<ConverterTypePair> pairs = new HashSet<>(2, 1f);
    pairs.add(ConverterTypePair.create(String.class, Character.class));
    pairs.add(ConverterTypePair.create(String.class, char.class));
    return pairs;
  }
}
