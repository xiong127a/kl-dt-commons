package com.zb.kl.kldtskeleton.digital_system.checker;

import com.zb.kl.kldtskeleton.digital_system.definition.ConnectionParam;
import com.zb.kl.kldtcommons.enums.DbType;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/27 11:30
 * @description: digital system checker
 */
public interface DigitalSystemChecker {

    /**
     * check param
     * @param entity
     * @return
     */
    boolean checkParam(ConnectionParam entity);

    /**
     * test connect
     * @param entity
     * @return
     */
    boolean checkConnect(ConnectionParam entity);

    /**
     * generate connect param
     * @param entity
     * @return
     */
    Map<String, Object> generateConnectParam(ConnectionParam entity);

    /**
     * obtain digital system type
     * @return
     */
    DbType getDigitalSystemType();

    /**
     * create checker instance
     * @return
     */
    DigitalSystemChecker createChecker();

}
