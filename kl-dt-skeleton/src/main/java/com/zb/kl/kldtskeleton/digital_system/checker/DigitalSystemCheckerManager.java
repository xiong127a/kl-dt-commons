package com.zb.kl.kldtskeleton.digital_system.checker;

import java.util.Collections;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author: guo hao
 * @date: 2024/2/27 11:41
 * @description: digital system checker manager
 */
public class DigitalSystemCheckerManager {

    private static final Map<String, DigitalSystemChecker> DIGITAL_SYSTEM_CHECKER_MAP = new ConcurrentHashMap<>();

    /**
     * init checker manager
     */
    public void init() {
        String name;
        for (DigitalSystemChecker checker : ServiceLoader.load(DigitalSystemChecker.class)) {

            name = checker.getDigitalSystemType().getName();

            if (DIGITAL_SYSTEM_CHECKER_MAP.containsKey(name)) {
                throw new IllegalStateException(String.format("Duplicate digital-system-plugin named '%s'", name));
            }

            DIGITAL_SYSTEM_CHECKER_MAP.put(name, checker.createChecker());
        }
    }

    /**
     * obtain digital system checker map
     * @return
     */
    public Map<String, DigitalSystemChecker> getDigitalSystemCheckerMap() {
        return Collections.unmodifiableMap(DIGITAL_SYSTEM_CHECKER_MAP);
    }

}
