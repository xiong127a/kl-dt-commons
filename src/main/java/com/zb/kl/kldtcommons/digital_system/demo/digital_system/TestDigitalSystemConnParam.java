package com.zb.kl.kldtcommons.digital_system.demo.digital_system;

import com.zb.kl.kldtcommons.digital_system.DigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.annocation.DigitalSystem;

/**
 * @author: guo hao
 * @date: 2024/2/1 10:02
 * @description:
 */
@DigitalSystem(code = "test", isDigitalSystem = false, isDigitalSystemConnParam = true)
public class TestDigitalSystemConnParam extends DigitalSystemConnParam {

    private static final long serialVersionUID = -1142244979554282474L;

    @Override
    protected void init() {
        // todo init connection param
        System.out.println("connect init");
    }

}
