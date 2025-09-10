package com.zb.kl.kldtskeleton.digital_system.definition;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:59
 * @description: abstract digital system adapter provider
 */

//@KLDigitalSystem(code = "AbstractDigitalSystemAdapterProvider")
public abstract class AbstractDigitalSystemAdapterProvider<D extends DigitalSystemConnParam, E>
        extends DigitalSystem<D, E>
        implements DigitalSystemAdapterProvider {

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
