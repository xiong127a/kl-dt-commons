package com.zb.kl.kldtcommons.digital_system.definition;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:59
 * @description: abstract digital system adapter provider
 */
public abstract class AbstractDigitalSystemAdapterProvider<D extends DigitalSystemConnParam>
        extends DigitalSystem<D>
        implements DigitalSystemAdapterProvider {

    private final List<Class<? extends DigitalSystemAdapter>> adapters = new ArrayList<>();

    @Override
    public List<Class<? extends DigitalSystemAdapter>> listAllAdapter() {
        return this.adapters;
    }

    @Override
    public void addAdapter(Class<? extends DigitalSystemAdapter> adapterClazz) {
        this.adapters.add(adapterClazz);
    }

    @Override
    public boolean isSupportAdapter(Class<? extends DigitalSystemAdapter> adapterClazz) {

        for (Class<?> adapter : this.adapters) {
            if (adapter.isAssignableFrom(adapterClazz)) {
                return true;
            }
        }

        return false;
    }

}
