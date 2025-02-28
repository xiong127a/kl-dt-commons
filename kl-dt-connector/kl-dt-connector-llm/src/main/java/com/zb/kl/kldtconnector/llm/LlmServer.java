package com.zb.kl.kldtconnector.llm;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import com.alibaba.fastjson.JSONObject;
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
     * @param content
     * @return
     */
    public com.zb.kl.kldtcommons.utils.response.Response chatNoStream(String content) {
        JSONObject jsonObject = new JSONObject();
        //e.g. http://192.168.20.67:3000/v1/chat/completions
        String chatUrlString = String.format("http://%s:%d/%s", customParam.getHost(), customParam.getPort(), customParam.getPath());
        Request request = createLlmRequest(chatUrlString, false, content);
        if (request == null) {
            return com.zb.kl.kldtcommons.utils.response.Response.failure("创建llm请求失败");
        }
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                //{"id":"18593","object":"chat.completion","created":1740712756,"model":"deepseek-r1-distill-qwen","choices":[{"index":0,"message":{"role":"assistant","content":"<think>\n\n</think>\n\n你好！很高兴见到你，有什么我可以帮忙的吗？无论是学习、工作还是生活中的问题，都可以告诉我哦！😊","tool_calls":null},"logprobs":null,"finish_reason":"stop"}],"usage":{"prompt_tokens":4,"total_tokens":34,"completion_tokens":30}}
                String responseBody = response.body().string();
                jsonObject = JSONObject.parseObject(responseBody);
                // 提取choices中的message的content字段
                String contentResponse = jsonObject.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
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