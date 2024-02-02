package com.zb.kl.kldtcommons.digital_system.demo.digital_model;

import com.zb.kl.kldtcommons.digital_system.DigitalSystemAdapter;

import java.util.Map;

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
