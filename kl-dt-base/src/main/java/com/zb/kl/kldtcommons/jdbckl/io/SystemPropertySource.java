
package com.zb.kl.kldtcommons.jdbckl.io;

import java.util.Properties;

/**
 * 系统配置
 *
 * @author wyt
 */
public class SystemPropertySource implements PropertySource {

  public static final int DEFAULT_ORDER = Integer.MIN_VALUE + 1000;

  @Override
  public int order() {
    return DEFAULT_ORDER;
  }

  @Override
  public Properties props() {
    return System.getProperties();
  }

}
