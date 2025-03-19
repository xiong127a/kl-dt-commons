package com.zb.kl.kldtskeleton.aitools.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * terminate工具类
 */
public final class TerminateUtils {

    private static final Logger LOG = LoggerFactory.getLogger(TerminateUtils.class);

    private TerminateUtils() {
    }

    /**
     * 调用browser-use工具
     */
    public static String invokeTerminate(String status) {
        LOG.info("invokeTerminate status={}", status);
        String result = String.format("The interaction has been completed with status:%S", status);
        return result;
    }

}

