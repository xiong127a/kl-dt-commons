package com.zb.kl.kldtcommons.digital_system.demo.digital_system;

import com.zb.kl.kldtcommons.digital_system.demo.digital_model.TestDigitalSystemAdapter;

/**
 * @author: guo hao
 * @date: 2024/2/1 10:10
 * @description:
 */
public class TestDigitalSystemAdapterImpl implements TestDigitalSystemAdapter {

    @Override
    public String getAspectModelName() {
        return null;
    }

    @Override
    public Object adapter(Object param) {
        // todo 具体业务
        System.out.println("adapter invoke");
        return "hello word";
    }
}
