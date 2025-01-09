package com.zb.kl.kldtcommons.jdbckl.io;

import java.util.Properties;

/**
 * 系统环境变量
 *
 * @author wyt
 */
public class SystemEnvPropertySource implements PropertySource {

  public static final int DEFAULT_ORDER = Integer.MIN_VALUE + 2000;

  private final Properties props = new Properties();

  public SystemEnvPropertySource() {
    props.putAll(System.getenv());
  }

  @Override
  public int order() {
    return DEFAULT_ORDER;
  }

  @Override
  public Properties props() {
    return props;
  }
}
