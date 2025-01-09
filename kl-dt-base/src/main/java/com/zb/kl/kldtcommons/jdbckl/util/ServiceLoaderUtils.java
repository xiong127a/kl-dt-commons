
package com.zb.kl.kldtcommons.jdbckl.util;

import lombok.experimental.UtilityClass;

import java.util.*;

/**
 * service loader utils
 *
 * @author wyt
 */
@UtilityClass
public class ServiceLoaderUtils {

  /**
   * 加载服务
   *
   * @param clazz 类
   * @param <T> 泛型
   * @return service
   */
  public <T> T loadService(Class<T> clazz) {
    T service = loadServiceOrNull(clazz);
    if (service == null) {
      throw new IllegalStateException(
          "Cannot find META-INF/services/" + clazz.getName() + " on classpath");
    }
    return service;
  }

  /**
   * 加载服务
   *
   * @param clazz 类
   * @param <T> 泛型
   * @return service or null
   */
  public <T> T loadServiceOrNull(Class<T> clazz) {
    Collection<T> services = loadServices(clazz);
    if (services.isEmpty()) {
      return null;
    }
    return services.iterator().next();
  }

  /**
   * 加载服务列表
   *
   * @param clazz 类
   * @param <T> 泛型
   * @return services
   */
  public <T> List<T> loadServices(Class<T> clazz) {
    return loadServices(clazz, null);
  }

  /**
   * 加载服务列表
   *
   * @param clazz 类
   * @param loader 类加载器
   * @param <T> 泛型
   * @return services
   */
  public <T> List<T> loadServices(Class<T> clazz, ClassLoader loader) {
    List<T> list = new ArrayList<>();
    ServiceLoader<T> serviceLoader;
    if (loader != null) {
      serviceLoader = ServiceLoader.load(clazz, loader);
    } else {
      serviceLoader = ServiceLoader.load(clazz);
    }
    Iterator<T> it = serviceLoader.iterator();
    if (it.hasNext()) {
      it.forEachRemaining(list::add);
      return list;
    }
    if (loader == null) {
      // for tccl
      serviceLoader = ServiceLoader.load(clazz, ServiceLoaderUtils.class.getClassLoader());
      it = serviceLoader.iterator();
      if (it.hasNext()) {
        it.forEachRemaining(list::add);
        return list;
      }
    }
    return list;
  }
}
