package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.Timestamp;
import java.time.*;
import java.time.chrono.JapaneseDate;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * java8 date
 *
 * @author wyt
 */
public class Java8DatePropertyHandlerKL implements PropertyHandler {

  private static final List<Class<?>> TYPES = Arrays.asList(Instant.class, JapaneseDate.class,
      LocalDateTime.class, LocalDate.class, LocalTime.class, OffsetDateTime.class,
      OffsetTime.class, ZonedDateTime.class);

  @Override
  public boolean supported(Class<?> type, Object value) {
    if (!(value instanceof Date)) {
      return false;
    }
    return TYPES.contains(type);
  }

  @Override
  public Object cast(Class<?> type, Object value) {
    Timestamp timestamp = new Timestamp(((Date) value).getTime());
    if (type == Instant.class) {
      value = timestamp.toInstant();
    } else if (type == JapaneseDate.class) {
      value = JapaneseDate.from(timestamp.toLocalDateTime());
    } else if (type == LocalDateTime.class) {
      value = timestamp.toLocalDateTime();
    } else if (type == LocalDate.class) {
      value = timestamp.toLocalDateTime().toLocalDate();
    } else if (type == LocalTime.class) {
      value = timestamp.toLocalDateTime().toLocalTime();
    } else if (type == OffsetDateTime.class) {
      value = OffsetDateTime.ofInstant(timestamp.toInstant(), ZoneId.systemDefault());
    } else if (type == OffsetTime.class) {
      value = timestamp.toLocalDateTime().atOffset(OffsetDateTime.now().getOffset()).toOffsetTime();
    } else if (type == ZonedDateTime.class) {
      value = ZonedDateTime.ofInstant(timestamp.toInstant(), ZoneId.systemDefault());
    }
    return value;
  }

}
