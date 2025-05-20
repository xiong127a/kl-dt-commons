package com.zb.kl.kldtskeleton.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;
import org.slf4j.MDC;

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

  public static JsLogger getScriptLogger(Class<?> logClass) {

    return getScriptLogger(logClass.getName());
  }

  public static JsLogger getScriptLogger(String logName) {

    String effectiveLogName = String.format("%s.%s", "script", logName);

    return new JsLogger(LoggerFactory.getLogger(effectiveLogName));
  }

}
