package com.zb.kl.kldtcommons.digital_system.definition;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:59
 * @description: abstract digital system adapter provider
 */
public abstract class AbstractDigitalSystemAdapterProvider<D extends DigitalSystemConnParam>
        extends DigitalSystem<D>
        implements DigitalSystemAdapterProvider {

    private final Map<Class<? extends DigitalSystemAdapter>, DigitalSystemAdapter> adapters = new HashMap<>();

    @Override
    public Map<Class<? extends DigitalSystemAdapter>, DigitalSystemAdapter> listAllAdapter() {
        return this.adapters;
    }

    @Override
    public void addAdapter(Class<? extends DigitalSystemAdapter> adapterClazz, DigitalSystemAdapter o) {
        this.adapters.put(adapterClazz, o);
    }

    @Override
    public boolean isSupportAdapter(Class<? extends DigitalSystemAdapter> adapterClazz) {

        for (Class<?> adapter : this.adapters.keySet()) {
            if (adapter.isAssignableFrom(adapterClazz)) {
                return true;
            }
        }

        return false;
    }

}
