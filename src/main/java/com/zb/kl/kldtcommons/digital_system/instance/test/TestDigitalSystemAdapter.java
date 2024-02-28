package com.zb.kl.kldtcommons.digital_system.instance.test;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;

/**
 * @author: guo hao
 * @date: 2024/2/1 9:58
 * @description: test digital system adapter
 */
public interface TestDigitalSystemAdapter extends DigitalSystemAdapter {

    /**
     * 适配方法
     * @param param
     * @return
     */
    Object adapter(Object param);

}
