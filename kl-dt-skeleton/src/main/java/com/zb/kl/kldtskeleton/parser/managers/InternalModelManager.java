package com.zb.kl.kldtskeleton.parser.managers;


import com.zb.kl.kldtmetadata.metadata.BaseDefinition;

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
public class InternalModelManager<K, V extends BaseDefinition> {

    protected Map<K, V> internalCache = new HashMap<>();

    public V get(K key) {
        return internalCache.get(key);
    }

    public V put(K key, V value) {
        return internalCache.put(key, value);
    }

    public void putAll(Map<? extends K, ? extends V> m) {
        internalCache.putAll(m);
    }

    public Set<K> keySet() {
        return internalCache.keySet();
    }

    public Collection<V> values() {
        return internalCache.values();
    }

    public boolean containsKey(K key) {
        return internalCache.containsKey(key);
    }
}
