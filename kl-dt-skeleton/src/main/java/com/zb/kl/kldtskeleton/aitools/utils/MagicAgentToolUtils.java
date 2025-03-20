package com.zb.kl.kldtskeleton.aitools.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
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
        LOG.info("invokeMagicAgentTool url={}, id={}", url, id);
        if (StrUtil.isEmpty(url)) {
            url = "http://localhost:5000/api/execute";
        }
        HttpResponse response = HttpUtil.createPost(url).execute();
        if (response.isOk()) {
            String result = response.body();
            System.out.println(result);
        } else {
            String errorMessage = response.body();
            System.err.println("请求失败: " + errorMessage);
        }
        return true;
    }

    public static void main(String[] args) {
        String invokeUrl = "http://localhost:5000/api/execute/17";
        HttpResponse response = HttpUtil.createPost(invokeUrl).execute();
        if (response.isOk()) {
            String result = response.body();
            System.out.println(result);
        } else {
            String errorMessage = response.body();
            System.err.println("请求失败: " + errorMessage);
        }
    }


}

