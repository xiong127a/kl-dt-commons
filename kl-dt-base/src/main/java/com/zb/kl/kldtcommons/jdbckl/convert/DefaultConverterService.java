package com.zb.kl.kldtcommons.jdbckl.convert;


import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.Map;

/**
 * 默认转换服务实现类
 *
 * @author wyt
 */
public class DefaultConverterService implements ConverterService, ConverterRegistry {

  private static DefaultConverterService sharedConverterService;

  /**
   * 转换器集合
   */
  private final Map<ConverterTypePair, Converter<Object, Object>> converters = new HashMap<>(8, 1);
  private final Map<ConverterTypePair, ArrayConverter> arrayConverters = new HashMap<>(8, 1);

  public DefaultConverterService() {
    addConverter(new StringToBooleanConverter()).addArrayConverter(new StringToArrayConverter(this))
        .addConverter(new StringToCharacterConverter())
        .addConverterFactory(new StringToNumberConverterFactory());
  }

  /**
   * 获取共享单例类型转换器
   *
   * @return 类型转换器
   */
  public static DefaultConverterService sharedConverterService() {
    DefaultConverterService cs = sharedConverterService;
    if (cs == null) {
      synchronized (DefaultConverterService.class) {
        cs = sharedConverterService;
        if (cs == null) {
          sharedConverterService = new DefaultConverterService();
        }
      }
    }
    return sharedConverterService;
  }

  @SuppressWarnings("unchecked")
  @Override
  public ConverterRegistry addConverter(Converter<?, ?> converter) {
    if(converter == null){
      throw new RuntimeException("converter must not be null");
    }
    for (ConverterTypePair pair : converter.pairs()) {
      converters.put(pair, (Converter<Object, Object>) converter);
    }
    return this;
  }

  @Override
  public ConverterRegistry addConverterFactory(ConverterFactory<?, ?> factory) {
    if(factory == null){
      throw new RuntimeException("factory must not be null");
    }
    factory.converters().forEach(this::addConverter);
    return this;
  }

  @Override
  public ConverterRegistry addArrayConverter(ArrayConverter converter) {
    if(converter == null){
      throw new RuntimeException("converter must not be null");
    }
    arrayConverters.put(converter.pair(), converter);
    return this;
  }

  @Override
  public boolean canConverter(Class<?> source, Class<?> target) {
    return source.equals(target) || converters
        .containsKey(ConverterTypePair.create(source, target));
  }

  @SuppressWarnings("unchecked")
  @Override
  public <T> T convert(Object source, Class<T> targetType) {
    if (source == null) {
      return null;
    }
    if (source.getClass().equals(targetType)) {
      return (T) source;
    }
    Converter<Object, Object> converter = converters
        .get(ConverterTypePair.create(source.getClass(), targetType));
    if (converter != null) {
      return (T) converter.convert(source);
    }
    if (targetType.isArray()) {
      ArrayConverter arrayConverter = arrayConverters
          .get(ConverterTypePair.create(source.getClass(), Array.class));
      if (arrayConverter != null) {
        return (T) arrayConverter.convert(source, source.getClass(), targetType);
      }
    }
    throw new RuntimeException(String.format("unsupported convert [%s] to [%s]", source, targetType));
  }
}
