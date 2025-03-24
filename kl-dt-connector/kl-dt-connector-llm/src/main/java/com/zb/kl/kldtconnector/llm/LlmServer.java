package com.zb.kl.kldtconnector.llm;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okio.BufferedSource;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;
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
                .readTimeout(180, TimeUnit.SECONDS) // 读取超时时间
                .writeTimeout(60, TimeUnit.SECONDS) // 写入超时时间
                .build();

    }

    /**
     * 创建大模型数据源连接http请求
     * @param urlString
     * @param streamFlag 是否流式
     * @param content {\"role\":\"user\",\"content\":\"" + content + "\"}
     * @return
     */
    private Request createLlmRequest(String urlString, Boolean streamFlag, String content) {
        try {
            //默认为非流式
            if (streamFlag == null) {
                streamFlag = false;
            }
            String requestBody = String.format("{\"stream\": %b,\"temperature\": %s, \"top_p\": %s, \"max_tokens\": %s, \"model\": \"%s\", \"messages\": %s}",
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

    private Request createQWLlmRequest(String urlString, Boolean streamFlag, String content) {
        try {
            //默认为非流式
//            if (streamFlag == null) {
//                streamFlag = false;
//            }

            JSONObject jsonObject = JSON.parseObject(content);
            // 添加上以后一直给函数调用建议
//            jsonObject.put("stream", streamFlag);
//            jsonObject.put("temperature", customParam.getTemperature());
//            jsonObject.put("top_p", customParam.getTopP());
//            jsonObject.put("max_tokens", customParam.getMaxTokens());
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(jsonObject.toJSONString(), mediaType);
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
    public String chatNoStream(String content) {
        JSONObject jsonObject;

        //e.g. http://192.168.20.67:3000/v1/chat/completions
        String chatUrlString = String.format("http://%s:%d/%s", customParam.getHost(), customParam.getPort(), customParam.getPath());
        //当前用户提问
//        String currentUserContent = "{\"role\":\"user\",\"content\":\"" + content + "\"}";
        Request request = createLlmRequest(chatUrlString, false, content);
        if (request == null) {
            log.error("创建llm请求失败");
            return null;
        }
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                jsonObject = JSONObject.parseObject(responseBody);
                // 提取choices中的message的content字段
                return jsonObject.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
            } else {
                return String.format("请求失败,状态码为%d,错误信息为%s", response.code(), response.body());
            }
        } catch (Exception e) {
            log.error("okHttpClient请求大模型异常,", e);
            return "请求处理异常";
        }
    }

    /**
     * 会话-非流式
     * @param content
     * @return
     */
    public JSONObject chatNoStreamOrigin(String content) {
        JSONObject jsonObject;

        //e.g. http://192.168.20.68:3000/v1/chat/completions
        String chatUrlString = String.format("http://%s:%d/%s", customParam.getHost(), customParam.getPort(), customParam.getPath());
        //当前用户提问
//        String currentUserContent = "{\"role\":\"user\",\"content\":\"" + content + "\"}";
        Request request = createQWLlmRequest(chatUrlString, false, content);
        if (request == null) {
            log.error("创建llm请求失败");
            return null;
        }
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                jsonObject = JSONObject.parseObject(responseBody);
                return jsonObject;
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("okHttpClient请求大模型异常,", e);
            return null;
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

        //当前用户提问
//        String currentUserContent = "{\"role\":\"user\",\"content\":\"" + content + "\"}";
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

}