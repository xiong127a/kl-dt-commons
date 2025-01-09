package com.zb.kl.kldtcommons.jdbckl.config;

import com.zb.kl.kldtcommons.jdbckl.util.MoreObjects;
import com.zb.kl.kldtcommons.jdbckl.util.Strings;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 属性
 *
 * @author wyt
 */
@Getter
@RequiredArgsConstructor
public class ConfigKey {

  private final String name;
  private final String defaultValue;

  public ConfigKey(String name) {
    this(name, null);
  }

  public String getValue() {
    return ConfigFactory.getProperty(name, defaultValue);
  }

  public String getValue(String defaultValue) {
    return Strings.firstOrNull(getValue(), defaultValue);
  }

  public <T> T castValue(Class<T> type) {
    String value = getValue();
    if (value == null) {
      return null;
    }
    if (type == String.class) {
      return type.cast(value);
    }
    return null;
  }

  public <T> T castValue(Class<T> type, T defaultValue) {
    return MoreObjects.firstOrNull(castValue(type), defaultValue);
  }
}
