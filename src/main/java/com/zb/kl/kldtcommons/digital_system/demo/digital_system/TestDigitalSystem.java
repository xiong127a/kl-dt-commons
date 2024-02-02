package com.zb.kl.kldtcommons.digital_system.demo.digital_system;

import com.zb.kl.kldtcommons.digital_system.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtcommons.digital_system.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.annocation.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.demo.digital_model.TestDigitalSystemAdapter;

/**
 * @author: guo hao
 * @date: 2024/1/31 18:55
 * @description: test digital system
 */
@DigitalSystem(code = "test", isDigitalSystem = true, isDigitalSystemConnParam = false)
public class TestDigitalSystem extends AbstractDigitalSystemAdapterProvider<TestDigitalSystemConnParam> {

    @Override
    public void init(TestDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        this.addAdapter(TestDigitalSystemAdapter.class);

        // todo init

        // example
        connParam.init();
    }

    @Override
    public boolean checkConnected() {

        // todo 校验连接状态

        return true;
    }

    @Override
    public DigitalSystemAdapter getAdapterInstance(Class<? extends DigitalSystemAdapter> adapterClazz) {
        return new TestDigitalSystemAdapterImpl();
    }
}
