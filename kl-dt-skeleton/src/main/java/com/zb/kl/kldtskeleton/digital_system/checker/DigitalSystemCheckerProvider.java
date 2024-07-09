package com.zb.kl.kldtskeleton.digital_system.checker;

import com.zb.kl.kldtcommons.enums.DbType;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/27 11:44
 * @description: digital system checker provider
 */
public class DigitalSystemCheckerProvider {

    private static final DigitalSystemCheckerManager DIGITAL_SYSTEM_CHECKER_MANAGER = new DigitalSystemCheckerManager();

    static {
        DIGITAL_SYSTEM_CHECKER_MANAGER.init();
    }

    /**
     * obtain digital-system-checker
     * @return
     */
    public static Map<String, DigitalSystemChecker> getDigitalSystemCheckerMap() {
        return DIGITAL_SYSTEM_CHECKER_MANAGER.getDigitalSystemCheckerMap();
    }

    /**
     * obtain digital-system-checker by type
     * @param dbType
     * @return
     */
    public static DigitalSystemChecker getDigitalSystemChecker(DbType dbType) {
        return getDigitalSystemCheckerMap().get(dbType.getName());
    }

}
