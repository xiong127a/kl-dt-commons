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
 * AI工具类
 */
public final class BrowserUseUtils {

    private static final Logger LOG = LoggerFactory.getLogger(BrowserUseUtils.class);

    private BrowserUseUtils() {
    }

    /**
     * 调用browser-use工具
     */
    public static String invokeBrowserUse(String browserUseUrl, String browserUseMethod, String apiKey, String baseUrl, String model, String task) {
        LOG.info("invokeBrowserUse apiKey={}, baseUrl={}, model={}, task={}", apiKey, baseUrl, model, task);
        //调用browserUse的接口地址
        String invokeBrowserUseUrl = browserUseUrl + "/" + browserUseMethod;

        // 使用 JSON 库构造请求体
        String requestBody = JSONUtil.createObj()
                .put("api_key", apiKey)
                .put("base_url", baseUrl)
                .put("model", model)
                .put("task", task)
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

    public static void main(String[] args) {
        String browserUseUrl = "http://localhost:5001/browserUse";
        String browserUseMehod = "run";
        String apiKey = "sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95";
        String baseUrl = "http://192.168.20.67:3000/v1";
        String model = "deepseek-r1-distill-qwen";
        String task = "去百度查一下北京今天的天气，返回气温";
        //String task = "去中国相关财经网站查一下小米集团2024年的财报，生成一个报告总结";
        //String task = "查一下明天北京到新加坡的机票价格，找出最便宜的直飞航班";
        //String task = "在百度搜索腾讯2024年报并分析，总结其内容生成分析报告md文件到本地";
        System.out.println(invokeBrowserUse(browserUseUrl, browserUseMehod, apiKey, baseUrl, model, task));
    }

    /*public static void main(String[] args) {
        String browserUseUrl = "http://localhost:5001/browserUse";
        String browserUseMehod = "run";
        String apiKey = "";
        String baseUrl = "http://192.168.20.67:3000/v1";
        String model = "QwQ-32B";
        String task = "去百度查一下北京今天的天气，返回气温";
        invokeBrowserUse(browserUseUrl, browserUseMehod, apiKey, baseUrl, model, task);
    }*/
}