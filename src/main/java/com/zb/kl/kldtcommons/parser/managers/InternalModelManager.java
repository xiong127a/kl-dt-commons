package com.zb.kl.kldtcommons.parser.managers;

import com.zb.kl.kldtcommons.metadata.BaseModelDefinition;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 内置模型管理器
 *
 * @author qianyue
 * @since 2024-04-25
 */
public class InternalModelManager<K, V extends BaseModelDefinition> {

    protected Map<K, V> internalCache = new HashMap<>();

    public V get(K key) {
        return internalCache.get(key);
    }

    public V put(K key, V value) {
        return internalCache.put(key, value);
    }

    public Set<K> keySet() {
        return internalCache.keySet();
    }

    public Collection<V> values() {
        return internalCache.values();
    }
}
