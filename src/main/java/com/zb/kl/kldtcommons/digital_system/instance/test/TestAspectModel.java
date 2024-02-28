package com.zb.kl.kldtcommons.digital_system.instance.test;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapterRequester;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystem;
import com.zb.kl.kldtcommons.skeleton.AspectModel;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/27 11:27
 * @description: test aspect model
 */
public class TestAspectModel extends AspectModel implements DigitalSystemAdapterRequester {

    private NoahDigitalSystem provider;

    private TestDigitalSystemAdapter adapter;

    public void setProvider(NoahDigitalSystem provider) {
        this.provider = provider;
    }

    @Override
    public Class<? extends DigitalSystemAdapter> getNeedAdapterClazz() {
        return FlightPlanAdapter.class;
    }

    /**
     * 可执行对象服务内容
     * @param param
     */
    public Object test(Map<String, Object> param) {

        Class<? extends DigitalSystemAdapter> clazz = this.getNeedAdapterClazz();

        if (!this.provider.isSupportAdapter(clazz)) {
            return null;
        }

        if (!this.provider.checkConnected()) {
            return null;
        }

        this.adapter = ((TestDigitalSystemAdapter) this.provider.getAdapterInstance(clazz));

        return this.adapter.adapter(param);
    }

}
