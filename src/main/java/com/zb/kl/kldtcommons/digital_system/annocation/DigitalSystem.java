package com.zb.kl.kldtcommons.digital_system.annocation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author: guo hao
 * @date: 2024/2/2 11:24
 * @description: digital system annotation
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface DigitalSystem {

    /**
     * Specify digital-system or digital-system-connection-param code
     * @return
     */
    String code();

    /**
     * Specify whether the class is digital-system
     * @return
     */
    boolean isDigitalSystem();

    /**
     * Specify whether the class is digital-system-connection-param
     * @return
     */
    boolean isDigitalSystemConnParam();

}
