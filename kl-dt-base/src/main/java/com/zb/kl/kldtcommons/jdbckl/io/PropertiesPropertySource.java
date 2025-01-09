package com.zb.kl.kldtcommons.jdbckl.io;

import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Properties;

/**
 * Properties配置属性源
 *
 * @author wyt
 */
@Accessors(chain = true)
public class PropertiesPropertySource implements PropertySource {

  private final Properties properties = new Properties();
  @Setter
  private int order;

  public void setProperty(String key, String value) {
    properties.setProperty(key, value);
  }

  public void remove(String key) {
    properties.remove(key);
  }

  public void clear() {
    properties.clear();
  }

  @Override
  public Properties props() {
    return properties;
  }

  @Override
  public int order() {
    return order;
  }
}
