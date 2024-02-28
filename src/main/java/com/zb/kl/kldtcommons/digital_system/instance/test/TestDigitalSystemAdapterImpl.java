package com.zb.kl.kldtcommons.digital_system.instance.test;

/**
 * @author: guo hao
 * @date: 2024/2/1 10:10
 * @description:
 */
public class TestDigitalSystemAdapterImpl implements TestDigitalSystemAdapter {

    private TestDigitalSystemConnParam connParam;

    public TestDigitalSystemAdapterImpl(TestDigitalSystemConnParam connParam) {
        this.connParam = connParam;
    }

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
