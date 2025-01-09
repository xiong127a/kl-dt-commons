package com.zb.kl.kldtcommons.jdbckl.config;

import com.zb.kl.kldtcommons.jdbckl.convert.DefaultConverterService;
import com.zb.kl.kldtcommons.jdbckl.io.PropertySource;
import com.zb.kl.kldtcommons.jdbckl.util.ClassUtils;
import com.zb.kl.kldtcommons.jdbckl.util.Strings;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.Field;

/**
 * 属性绑定器
 *
 * @author wyt
 */
@RequiredArgsConstructor
public class Binder {

  private final PropertySource source;

  /**
   * 绑定属性到类
   *
   * @param clazz 类型
   * @param <T> 泛型
   * @return obj
   */
  public <T> T bind(Class<T> clazz) {
    return bind(clazz, Strings.DOT);
  }

  /**
   * 绑定指定前缀属性到类
   *
   * @param clazz 类型
   * @param prefix 前缀
   * @param <T> 泛型
   * @return obj
   */
  public <T> T bind(Class<T> clazz, String prefix) {
    T obj;
    try {
      obj = clazz.getConstructor().newInstance();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    Class<?> actualClass = ClassUtils.getActualClass(clazz);
    boolean b = (prefix == null || Strings.DOT.equals(prefix)) && actualClass
        .isAnnotationPresent(ValueConfig.class);
    if (b) {
      prefix = actualClass.getAnnotation(ValueConfig.class).value();
    }
    return clazz.cast(bind(obj, prefix));
  }

  /**
   * 绑定属性到对象实例
   *
   * @param obj 对象实例
   * @param prefix 属性前缀
   * @param <T> 泛型
   * @return obj
   */
  public <T> T bind(T obj, String prefix) {
    if (!Strings.hasText(prefix) || Strings.DOT.equals(prefix)) {
      prefix = null;
    }
    for (Field field : ClassUtils.getAllDeclaredFields(obj.getClass())) {
      bindField(obj, field, prefix);
    }
    return obj;
  }

  private void bindField(Object obj, Field field, String prefix) {
    if (field.isAnnotationPresent(Ignore.class)) {
      return;
    }
    String key = field.getName();
    boolean wrap = false;
    if (field.isAnnotationPresent(Value.class)) {
      key = field.getAnnotation(Value.class).value();
      wrap = true;
    } else if (prefix != null) {
      key = prefix + Strings.DOT + key;
    }
    Object value = getProperty(key, field.getType(), wrap);
    if (value != null) {
      ClassUtils.setValue(obj, field, value);
      return;
    }
    if (!ClassUtils.isJavaInternalType(field.getType()) && source
        .containPrefix(key + Strings.DOT)) {
      value = ClassUtils.getValue(obj, field);
      if (value == null) {
        value = bind(field.getType(), key);
        ClassUtils.setValue(obj, field, value);
      } else {
        bind(value, key);
      }
    }
  }

  private Object getProperty(String key, Class<?> type, boolean wrap) {
    String value;
    if (wrap) {
      value = source.getPlaceholderProperty(key);
    } else {
      value = source.getProperty(key);
    }
    return DefaultConverterService.sharedConverterService().convert(value, type);
  }


}
