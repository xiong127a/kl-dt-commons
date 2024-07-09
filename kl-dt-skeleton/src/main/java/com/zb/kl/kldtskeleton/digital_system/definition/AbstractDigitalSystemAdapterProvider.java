package com.zb.kl.kldtskeleton.digital_system.definition;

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

    protected final Map<Class<? extends DigitalSystemAdapter>, Class<? extends DigitalSystemAdapter>> adaptersClazzMap = new HashMap<>();
    protected final Map<Class<? extends DigitalSystemAdapter>, DigitalSystemAdapter> classToAdaptersMap = new HashMap<>();
    private final Map<String, DigitalSystemAdapter> adapters = new HashMap<>();

    @Override
    public Map<String, DigitalSystemAdapter> listAllAdapter() {
        return this.adapters;
    }

    public DigitalSystemAdapter getDigitalSystemAdapter(Class<? extends DigitalSystemAdapter> clazz) {
        return classToAdaptersMap.get(clazz);
    }

    @Override
    public void addAdapter(String abilityId, String digitalTwinId, String propertyId, Class<? extends DigitalSystemAdapter> adapterClazz, DigitalSystemAdapter o) {
        String adapterImplKey = generateAdapterImplKey(abilityId, digitalTwinId, propertyId, adapterClazz);

        this.adapters.put(adapterImplKey, o);
        this.classToAdaptersMap.put(adapterClazz, o);
    }

    protected String generateAdapterImplKey(String abilityId, String digitalTwinId, String propertyId, Class<? extends DigitalSystemAdapter> adapterClazz) {
        return String.format("%s_%s_%s_%s", abilityId, digitalTwinId, propertyId, adapterClazz.getName());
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
