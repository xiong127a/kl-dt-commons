package com.zb.kl.kldtcommons.jdbckl.config;

import com.zb.kl.kldtcommons.jdbckl.CoreConfigKeys;
import com.zb.kl.kldtcommons.jdbckl.plugin.Plugin;
import com.zb.kl.kldtcommons.jdbckl.util.Strings;

/**
 * 配置插件
 *
 * @author wyt
 */
public class ConfigPlugin implements Plugin {

  @Override
  public void start() {
    ConfigFactory.loadProperties("classpath*:*.yml");
    String overridePath = CoreConfigKeys.CONFIG_OVERRIDE_PATH.getValue();
    if (Strings.hasText(overridePath)) {
      ConfigFactory.loadProperties(overridePath.split(Strings.COMMA));
    }
  }

  @Override
  public void stop() {
    ConfigFactory.clear();
  }

  @Override
  public int order() {
    return Integer.MIN_VALUE;
  }
}
