package com.zb.kl.kldtcommons.digital_system.instance.noah.test;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapterRequester;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtcommons.skeleton.AspectModel;

/**
 * @author: guo hao
 * @date: 2024/3/1 17:43
 * @description:
 */
public class FlightPathAspectModel extends AspectModel implements DigitalSystemAdapterRequester {

    private NoahDigitalSystem provider;

    private FlightPathAdapter adapter;

    public void setProvider(NoahDigitalSystem provider) {
        this.provider = provider;
    }

    @Override
    public Class<? extends DigitalSystemAdapter> getNeedAdapterClazz() {
        return FlightPathAdapter.class;
    }

    /**
     * 可执行对象服务内容
     */
    public void test() {
        try {
            Class<? extends DigitalSystemAdapter> clazz = this.getNeedAdapterClazz();

            if (!this.provider.isSupportAdapter(clazz)) {
                return;
            }

            if (!this.provider.checkConnected()) {
                return;
            }

            this.adapter = ((FlightPathAdapter) this.provider.getAdapterInstance(clazz));

            this.adapter.processFlightPath();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
