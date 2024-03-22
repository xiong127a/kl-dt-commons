package com.zb.kl.kldtcommons.digital_system.definition;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:59
 * @description: abstract digital system adapter provider
 */
public abstract class AbstractDigitalSystemAdapterProvider<D extends DigitalSystemConnParam>
        extends DigitalSystem<D>
        implements DigitalSystemAdapterProvider {

    private final Map<String, DigitalSystemAdapter> adapters = new HashMap<>();
    protected final Map<Class<? extends DigitalSystemAdapter>, Class<? extends DigitalSystemAdapter>> adaptersClazzMap = new HashMap<>();

    @Override
    public Map<String, DigitalSystemAdapter> listAllAdapter() {
        return this.adapters;
    }

    @Override
    public void addAdapter(String digitalTwinName, String propertyName, Class<? extends DigitalSystemAdapter> adapterClazz, DigitalSystemAdapter o) {
        String adapterImplKey = generateAdapterImplKey(digitalTwinName, propertyName, adapterClazz);

        this.adapters.put(adapterImplKey, o);
    }

    protected String generateAdapterImplKey(String digitalTwinName, String propertyName, Class<? extends DigitalSystemAdapter> adapterClazz) {
        String adapterImplKey = String.format("%s_%s_%s", digitalTwinName, propertyName, adapterClazz.getName());
        return adapterImplKey;
    }

    @Override
    public boolean isSupportAdapter(Class<? extends DigitalSystemAdapter> adapterClazz) {

        /*for (Class<?> adapter : this.adapters.keySet()) {
            if (adapter.isAssignableFrom(adapterClazz)) {
                return true;
            }
        }*/

        return false;
    }

}
