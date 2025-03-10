package com.zb.kl.kldtskeleton.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 *
 *
 * @author wangxy
 * @since 2019-12-05
 */
public final class LoggerUtils {

  private LoggerUtils() {
  }

  public static Logger getScriptLogger(Class<?> logClass) {

    return getScriptLogger(logClass.getName());
  }

  public static Logger getScriptLogger(String logName) {

    String effectiveLogName = String.format("%s.%s", "script", logName);

    return LoggerFactory.getLogger(effectiveLogName);
  }

}
