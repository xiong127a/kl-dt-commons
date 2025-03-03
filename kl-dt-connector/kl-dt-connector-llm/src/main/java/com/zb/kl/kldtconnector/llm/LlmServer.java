package com.zb.kl.kldtconnector.llm;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import com.alibaba.fastjson.JSONObject;
import okio.BufferedSource;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 大模型服务
 */
@Slf4j
@Data
public class LlmServer {
    //数据源实例id
    private final String id;
    //数据源类型
    private final String dbType;
    //LLM连接信息
    private final LlmCustomParam customParam;
    private OkHttpClient okHttpClient;
    @Resource
    private IgniteCacheAble igniteCacheAble;

    public LlmServer(String id, String dbType, LlmCustomParam customParam) {
        this.id = id;
        this.dbType = dbType;
        this.customParam = customParam;
        // 创建OkHttpClient连接池，并增加超时配置
        this.okHttpClient = new OkHttpClient.Builder()
                .connectionPool(new ConnectionPool(100, 5, TimeUnit.MINUTES)) // 设置连接池
                .connectTimeout(30, TimeUnit.SECONDS) // 连接超时时间
                .readTimeout(60, TimeUnit.SECONDS) // 读取超时时间
                .writeTimeout(60, TimeUnit.SECONDS) // 写入超时时间
                .build();

    }

    /**
     * 创建大模型数据源连接http请求
     * @param urlString
     * @param streamFlag 是否流式
     * @param content
     * @return
     */
    private Request createLlmRequest(String urlString, Boolean streamFlag, String content) {
        try {
            //默认为非流式
            if (streamFlag == null){
                streamFlag = false;
            }
            String requestBody = String.format("{\"stream\": %b,\"temperature\": %s, \"top_p\": %s, \"max_tokens\": %s, \"model\": \"%s\", \"messages\": [{\"content\": \"%s\", \"role\": \"user\"}]}",
                    streamFlag, customParam.getTemperature(), customParam.getTopP(), customParam.getMaxTokens(), customParam.getModel(), content);
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(requestBody, mediaType);
            return new Request.Builder()
                    .url(urlString)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", customParam.getSecretKey())
                    .build();
        } catch (Exception e) {
            log.error("createLlmRequest error,e={}", e);
            return null;
        }
    }

    /**
     * 会话-非流式
     * @param sessionid 会话ID
     * @param content
     * @return
     */
    public com.zb.kl.kldtcommons.utils.response.Response chatNoStream(String sessionid, String content) {
        JSONObject jsonObject = new JSONObject();
        // 从Ignite缓存中获取会话历史
        String chatHistoryKey = "llm_chatHistory_" + sessionid;
        String chatHistoryJson = "";
        if(igniteCacheAble != null){
            chatHistoryJson = igniteCacheAble.getString(chatHistoryKey);
        }
        StringBuilder historyBuilder = new StringBuilder();
        if (StrUtil.isNotEmpty(chatHistoryJson)) {
            historyBuilder.append(chatHistoryJson).append(",");
        }
        historyBuilder.append("{\"user\":\"").append(content).append("\"}");

        //e.g. http://192.168.20.67:3000/v1/chat/completions
        String chatUrlString = String.format("http://%s:%d/%s", customParam.getHost(), customParam.getPort(), customParam.getPath());
        //Request request = createLlmRequest(chatUrlString, false, historyBuilder.toString());
        Request request = createLlmRequest(chatUrlString, false, content);
        if (request == null) {
            return com.zb.kl.kldtcommons.utils.response.Response.failure("创建llm请求失败");
        }
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                jsonObject = JSONObject.parseObject(responseBody);
                // 提取choices中的message的content字段
                String contentResponse = jsonObject.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
                // 更新会话历史
                if (chatHistoryJson != null) {
                    historyBuilder.append(",");
                }
                historyBuilder.append("{\"model\":\"").append(contentResponse).append("\"}");
                //将本次问答数据放入会话历史
                if (igniteCacheAble != null){
                    igniteCacheAble.addValue(chatHistoryKey, historyBuilder.toString());
                }
                return com.zb.kl.kldtcommons.utils.response.Response.success("大模型调用成功", contentResponse);
            } else {
                return com.zb.kl.kldtcommons.utils.response.Response.failure(String.format("请求失败,状态码为%d,错误信息为%s", response.code(), response.body().string()));
            }
        } catch (Exception e) {
            log.error("okHttpClient请求大模型异常,e={}", e);
            return com.zb.kl.kldtcommons.utils.response.Response.failure("请求处理异常");
        }
    }

    /**
     * 会话-流式
     * @param content
     * @return
     */
    public Flux<String> chatStream(String content) {
        //e.g. http://192.168.20.67:3000/v1/chat/completions
        String chatUrlString = String.format("http://%s:%d/%s", customParam.getHost(), customParam.getPort(), customParam.getPath());
        Request request = createLlmRequest(chatUrlString, true, content);
        if (request == null) {
            return Flux.error(new RuntimeException("创建llm请求失败"));
        }
        //创建流式响应
        return Flux.create(sink -> {
            try (Response response = okHttpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    ResponseBody responseBody = response.body();
                    if (responseBody != null) {
                        BufferedSource source = responseBody.source();
                        while (!source.exhausted()) {
                            String line = source.readUtf8Line();
                            if (line != null && line.startsWith("data: ")) {
                                String jsonData = line.substring("data: ".length());
                                //大模型回答以[DONE]结束
                                if (!jsonData.equals("[DONE]")) {
                                    JSONObject jsonObject = JSONObject.parseObject(jsonData);
                                    String deltaContent = jsonObject.getJSONArray("choices").getJSONObject(0).getJSONObject("delta").getString("content");
                                    if (deltaContent != null) {
                                        sink.next(deltaContent);
                                    }
                                }
                            }
                        }
                    }
                    sink.complete();
                } else {
                    sink.error(new RuntimeException(String.format("请求失败,状态码为%d,错误信息为%s", response.code(), response.body().string())));
                }
            } catch (Exception e) {
                log.error("okHttpClient请求大模型异常,e={}", e);
                sink.error(e);
            }
        });
    }

    /**
     * llm
     * @param content
     * @return
     */
    public JSONObject llmNoStream(String content) {
        JSONObject jsonObject = new JSONObject();
        String llmUrlString = String.format("http://%s:%d/%s", customParam.getHost(), customParam.getPort(), customParam.getPath());
        Request request = createLlmRequest(llmUrlString, false, content);
        if (request == null) {
            return jsonObject;
        }
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                jsonObject = JSONObject.parseObject(responseBody);
                // 提取choices中的message的content字段
                String contentResponse = jsonObject.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
                jsonObject.clear();
                jsonObject.put("content", contentResponse);
            } else {
                System.out.println("POST request not worked");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return jsonObject;
    }
}