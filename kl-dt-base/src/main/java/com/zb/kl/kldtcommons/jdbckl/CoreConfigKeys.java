package com.zb.kl.kldtcommons.jdbckl;

import com.zb.kl.kldtcommons.jdbckl.config.ConfigKey;
import lombok.experimental.UtilityClass;

/**
 * core config keys
 *
 * @author wyt
 */
@UtilityClass
public class CoreConfigKeys {

  public final ConfigKey CACHE_CLASS = new ConfigKey("kl.cache.class");

  public final ConfigKey CLASS_SCAN = new ConfigKey("kl.class.scan");

  public final ConfigKey AOP_ENABLED = new ConfigKey("kl.aop.enabled", "true");

  public final ConfigKey COMPILER_OPTIONS = new ConfigKey("kl.compiler.options");

  public final ConfigKey CONFIG_OVERRIDE_PATH = new ConfigKey("kl.config.override.path");

  public final ConfigKey I18N_PATH = new ConfigKey("kl.i18n.path",
      "classpath:message/*.properties");
  public final ConfigKey I18N_LANGUAGE = new ConfigKey("kl.i18n.language", "zh");
  public final ConfigKey I18N_COUNTRY = new ConfigKey("kl.i18n.country", "CN");
  public final ConfigKey I18N_PARAM_KEY = new ConfigKey("kl.i18n.param.key", "locale");
  public final ConfigKey I18N_SESSION_KEY = new ConfigKey("kl.i18n.session.key",
      "I18N_SESSION_LOCALE");

  public final ConfigKey TEMP_DIR = new ConfigKey("kl.temp.dir");

  public final ConfigKey THREAD_POOL_SIZE = new ConfigKey("kl.threadPool.size", "10");
  public final ConfigKey THREAD_POOL_QUEUE = new ConfigKey("kl.threadPool.queue", "100000");

  public final ConfigKey WHEEL_TIMER_WHEEL_SIZE = new ConfigKey("kl.wheelTimer.wheelSize",
      "60");
  public final ConfigKey WHEEL_TIMER_POOL_SIZE = new ConfigKey("kl.wheelTimer.poolSize", "10");
  public final ConfigKey WHEEL_TIMER_TIMEOUT = new ConfigKey("kl.wheelTimer.timeout", "100");

  public final ConfigKey RESIDENT_POOL_MAX_SIZE = new ConfigKey("kl.residentPool.maxSize",
      "100");

  public final ConfigKey AIO_USE_FUTURE = new ConfigKey("kl.aio.future", "false");

  public final ConfigKey HTTP_REQUEST_HOLDER_ENABLED = new ConfigKey(
      "kl.httpRequest.holder.enabled", "true");

}
