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
        try {
            LOG.info("invokeMagicAgentTool url={}, id={}", url, id);
            if (StrUtil.isEmpty(url)) {
                url = "http://localhost:5000/api/execute/" + id;
            }
            HttpResponse response = HttpUtil.createPost(url).execute();
            if (response.isOk()) {
                String result = response.body();
                System.out.println(result);
            } else {
                String errorMessage = response.body();
                LOG.error("MagicAgentTool执行失败,errorMessage={}", errorMessage);
                return false;
            }
        } catch (Exception e) {
            LOG.error("invokeMagicAgentTool执行异常,e={}", e);
            return false;
        }
        return true;
    }

    public static void main(String[] args) {
        invokeMagicAgentTool(null, "24");
    }

}

