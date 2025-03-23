package com.zb.kl.kldtskeleton.aitools.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import org.apache.commons.lang.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * browser-use工具调用工具类
 */
public final class BrowserUseToolUtils {

    private static final Logger LOG = LoggerFactory.getLogger(BrowserUseToolUtils.class);

    private BrowserUseToolUtils() {
    }

    /**
     * 调用browser-use工具
     */
    public static String invokeBrowserUseTool(String action, String url, Integer index, String text, String script, Integer scrollAmount, Integer tabId) {
        //调用browserUse的接口地址
        String invokeBrowserUseUrl = "http://localhost:5002/browserUseTool/execute";

        // 使用 JSON 库构造请求体
        String requestBody = JSONUtil.createObj()
                .put("action", action)
                .put("url", url)
                .put("index", index)
                .put("text", text)
                .put("script", script)
                .put("scroll_amount", scrollAmount)
                .put("tab_id", tabId)
                .toString();

        try {
            // 创建 POST 请求
            HttpResponse response = HttpRequest.post(invokeBrowserUseUrl)
                    .body(requestBody)
                    .header("Accept", "text/event-stream") // 设置接收 SSE 数据的头部
                    .execute();

            // 检查响应状态
            if (response.isOk()) {
                // 读取流式数据
                BufferedReader reader = new BufferedReader(new InputStreamReader(response.bodyStream(), StandardCharsets.UTF_8));

                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    LOG.info("接收到的 SSE 数据: {}", line); // 打印接收到的 SSE 数据
                    // 解码 Unicode 字符
                    String decodedLine = StringEscapeUtils.unescapeJava(line);
                    result.append(decodedLine).append("\n");
                }
                return result.toString();
            } else {
                String errorMessage = response.body();
                LOG.error("请求失败: {}", errorMessage);
                return JSONUtil.createObj().put("error", errorMessage).toString();
            }
        } catch (Exception e) {
            LOG.error("请求发生异常: ", e);
            return JSONUtil.createObj().put("error", e.getMessage()).toString();
        }
    }
}