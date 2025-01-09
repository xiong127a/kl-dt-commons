package com.zb.kl.kldtcommons.jdbckl.io;

import com.zb.kl.kldtcommons.jdbckl.util.PlaceHolderHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/**
 * 多重组合配置属性源
 *
 * @author wyt
 */
public class MultiPropertySource implements PropertySource {

  private final List<PropertySource> sources = new ArrayList<>();

  public MultiPropertySource addSource(PropertySource source) {
    if (!this.sources.contains(source)) {
      this.sources.add(source);
      Collections.sort(sources);
    }
    return this;
  }

  public MultiPropertySource clear() {
    sources.clear();
    return this;
  }

  @Override
  public Properties props() {
    Properties props = new Properties();
    for (int i = sources.size() - 1; i >= 0; i--) {
      props.putAll(sources.get(i).props());
    }
    return props;
  }

  @Override
  public String getProperty(String key) {
    for (PropertySource source : sources) {
      String value = source.props().getProperty(key);
      if (value != null) {
        return getPlaceholderProperty(value);
      }
    }
    return null;
  }

  @Override
  public String getPlaceholderProperty(String placeholder) {
    return PlaceHolderHelper.DEFAULT_HELPER.replacePlaceholders(placeholder, this::getRawProperty);
  }

  @Override
  public boolean containPrefix(String prefix) {
    for (PropertySource source : sources) {
      if (source.containPrefix(prefix)) {
        return true;
      }
    }
    return false;
  }
}
