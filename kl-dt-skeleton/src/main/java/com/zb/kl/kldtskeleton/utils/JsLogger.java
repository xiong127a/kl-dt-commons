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
 * @since 2025-05-15
 */
public final class JsLogger {

  private static final String MDC_LINE_NUMBER_KEY = "jsLine";

  private Logger logger;

  JsLogger(Logger logger) {

    this.logger = logger;
  }

  public Logger getNativeLogger() {

    return logger;
  }

  public String getName() {

    return logger.getName();
  }

  public boolean isTraceEnabled() {

    return logger.isTraceEnabled();
  }

  public void trace(String lineNumber , String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.trace(msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void trace(String lineNumber , String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.trace(format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void trace(String lineNumber , String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.trace(format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void trace(String lineNumber , String format, Object... arguments) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.trace(format, arguments);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void trace(String lineNumber , String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.trace(msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }

  }

  public boolean isTraceEnabled(Marker marker) {

    return logger.isTraceEnabled(marker);
  }

  public void trace(String lineNumber , Marker marker, String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.trace(marker, msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void trace(String lineNumber , Marker marker, String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.trace(marker, format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void trace(String lineNumber , Marker marker, String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.trace(marker, format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void trace(String lineNumber , Marker marker, String format, Object... argArray) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.trace(marker, format, argArray);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void trace(String lineNumber , Marker marker, String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(marker, msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public boolean isDebugEnabled() {

    return logger.isDebugEnabled();
  }

  public void debug(String lineNumber , String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void debug(String lineNumber , String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void debug(String lineNumber , String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void debug(String lineNumber , String format, Object... arguments) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(format, arguments);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void debug(String lineNumber , String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public boolean isDebugEnabled(Marker marker) {

    return logger.isDebugEnabled(marker);
  }

  public void debug(String lineNumber , Marker marker, String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(marker, msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void debug(String lineNumber , Marker marker, String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(marker, format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void debug(String lineNumber , Marker marker, String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(marker, format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void debug(String lineNumber , Marker marker, String format, Object... arguments) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(marker, format, arguments);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void debug(String lineNumber , Marker marker, String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.debug(marker, msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public boolean isInfoEnabled() {

    return logger.isInfoEnabled();
  }

  public void info(String lineNumber , String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }

  }

  public void info(String lineNumber , String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void info(String lineNumber , String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void info(String lineNumber , String format, Object... arguments) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(format, arguments);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void info(String lineNumber , String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public boolean isInfoEnabled(Marker marker) {

    return logger.isInfoEnabled();
  }

  public void info(String lineNumber , Marker marker, String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(marker, msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void info(String lineNumber , Marker marker, String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(marker, format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void info(String lineNumber , Marker marker, String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(marker, format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void info(String lineNumber , Marker marker, String format, Object... arguments) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(marker, format, arguments);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void info(String lineNumber , Marker marker, String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.info(marker, msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public boolean isWarnEnabled() {

    return logger.isWarnEnabled();
  }

  public void warn(String lineNumber , String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void warn(String lineNumber , String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void warn(String lineNumber , String format, Object... arguments) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(format, arguments);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void warn(String lineNumber , String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void warn(String lineNumber , String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public boolean isWarnEnabled(Marker marker) {

    return logger.isWarnEnabled(marker);
  }

  public void warn(String lineNumber , Marker marker, String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(marker, msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void warn(String lineNumber , Marker marker, String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(marker, format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void warn(String lineNumber , Marker marker, String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(marker, format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void warn(String lineNumber , Marker marker, String format, Object... arguments) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(marker, format, arguments);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void warn(String lineNumber , Marker marker, String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.warn(marker, msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public boolean isErrorEnabled() {

    return logger.isErrorEnabled();
  }

  public void error(String lineNumber , String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void error(String lineNumber , String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void error(String lineNumber , String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void error(String lineNumber , String format, Object... arguments) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(format, arguments);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void error(String lineNumber , String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public boolean isErrorEnabled(Marker marker) {

    return logger.isErrorEnabled();
  }

  public void error(String lineNumber , Marker marker, String msg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(marker, msg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void error(String lineNumber , Marker marker, String format, Object arg) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(marker, format, arg);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void error(String lineNumber , Marker marker, String format, Object arg1, Object arg2) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(marker, format, arg1, arg2);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void error(String lineNumber , Marker marker, String format, Object... arguments) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(marker, format, arguments);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

  public void error(String lineNumber , Marker marker, String msg, Throwable t) {

    try {
      MDC.put(MDC_LINE_NUMBER_KEY, lineNumber);

      logger.error(marker, msg, t);
    } finally {

      MDC.remove(MDC_LINE_NUMBER_KEY);
    }
  }

}
