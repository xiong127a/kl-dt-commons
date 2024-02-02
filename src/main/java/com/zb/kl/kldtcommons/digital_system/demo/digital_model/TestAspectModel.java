package com.zb.kl.kldtcommons.digital_system.demo.digital_model;

import com.zb.kl.kldtcommons.digital_system.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.DigitalSystemAdapterRequester;
import com.zb.kl.kldtcommons.digital_system.demo.digital_system.TestDigitalSystem;
import com.zb.kl.kldtcommons.skeleton.AspectModel;

import java.util.HashMap;

/**
 * @author: guo hao
 * @date: 2024/2/1 9:56
 * @description: test aspect model
 */
public class TestAspectModel extends AspectModel implements DigitalSystemAdapterRequester {

    private TestDigitalSystem provider;

    private TestDigitalSystemAdapter adapter;

    public void setProvider(TestDigitalSystem provider) {
        this.provider = provider;
    }

    @Override
    public Class<? extends DigitalSystemAdapter> getNeedAdapterClazz() {
        return TestDigitalSystemAdapter.class;
    }

    /**
     * 可执行对象服务内容
     * @param param
     */
    public Object test(Object param) {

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
