package com.zb.kl.kldtskeleton.aitools.utils;

import cn.hutool.http.HttpUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 录屏回放工具（阿山智能体）
 */
public final class MagicAgentToolUtils {

    private static final Logger LOG = LoggerFactory.getLogger(MagicAgentToolUtils.class);

    private MagicAgentToolUtils() {
    }

    /**
     * 调用browser-use工具
     */
    public static Boolean invokeMagicAgentTool(String url, String id) {
        LOG.info("invokeMagicAgentTool id={}", id);
        String invokeUrl = String.format("%s/%s", url, id);
        HttpUtil.post(invokeUrl, "");
        return true;
    }

}

