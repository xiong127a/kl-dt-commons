package com.zb.kl.kldtconnector.llm;

import okhttp3.*;
import com.alibaba.fastjson.JSONObject;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 大模型服务
 */
public class LlmServer {
    //数据源实例id
    private final String id;
    //数据源类型
    private final String dbType;
    //LLM连接信息
    private final LlmCustomParam customParam;

    private OkHttpClient okHttpClient;

    public LlmServer(String id, String dbType, LlmCustomParam customParam) {
        this.id = id;
        this.dbType = dbType;
        this.customParam = customParam;
        // 创建OkHttpClient连接池
        this.okHttpClient = new OkHttpClient.Builder()
                .connectionPool(new ConnectionPool(100, 5, TimeUnit.MINUTES)) // 设置连接池
                .build();
    }

    /**
     * 创建大模型数据源连接实例
     * @param urlString
     * @param content
     * @return
     */
    private Request createRequest(String urlString, String content) {
        try {
            String requestBody = String.format("{\"temperature\": %.1f, \"top_p\": %.2f, \"max_tokens\": %d, \"model\": \"%s\", \"stream\": false, \"messages\": [{\"content\": \"%s\", \"role\": \"user\"}]}",
                    customParam.getTemperature(), customParam.getTopP(), customParam.getMaxTokens(), customParam.getModel(), content);
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(requestBody, mediaType);
            return new Request.Builder()
                    .url(urlString)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", customParam.getSecretKey())
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 会话
     * @param content
     * @return
     */
    public JSONObject chat(String content) {
        JSONObject jsonObject = new JSONObject();
        //e.g. http://192.168.20.67:3000/v1/chat/completions
        String chatUrlString = String.format("http://%s:%d/%s", customParam.getHost(), customParam.getPort(), customParam.getPath());
        Request request = createRequest(chatUrlString, content);
        if (request == null) {
            return jsonObject;
        }
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                jsonObject = JSONObject.parseObject(responseBody);
            } else {
                System.out.println("POST request not worked");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return jsonObject;
    }

    /**
     * llm
     * @param content
     * @return
     */
    public JSONObject llm(String content) {
        JSONObject jsonObject = new JSONObject();
        String llmUrlString = String.format("http://%s:%d/%s", customParam.getHost(), customParam.getPort(), customParam.getPath());
        Request request = createRequest(llmUrlString, content);
        if (request == null) {
            return jsonObject;
        }
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                jsonObject = JSONObject.parseObject(responseBody);
            } else {
                System.out.println("POST request not worked");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return jsonObject;
    }
}