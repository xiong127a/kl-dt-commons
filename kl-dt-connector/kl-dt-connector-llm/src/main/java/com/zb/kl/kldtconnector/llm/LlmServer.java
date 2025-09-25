package com.zb.kl.kldtconnector.llm;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okio.BufferedSource;
import reactor.core.publisher.Flux;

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
//    private OkHttpClient OkHttpClients.getClient();
    @Resource
    private IgniteCacheAble igniteCacheAble;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public LlmServer(String id, String dbType, LlmCustomParam customParam) {
        this.id = id;
        this.dbType = dbType;
        this.customParam = customParam;
        // 创建OkHttpClient连接池，并增加超时配置
        // 不同llmServer实例使用一个okHttpClient连接池 
//        this.OkHttpClients.getClient() = new OkHttpClient.Builder()
//                .connectionPool(new ConnectionPool(100, 5, TimeUnit.MINUTES)) // 设置连接池
//                .connectTimeout(30, TimeUnit.SECONDS) // 连接超时时间
//                .readTimeout(300, TimeUnit.SECONDS) // 读取超时时间
//                .writeTimeout(60, TimeUnit.SECONDS) // 写入超时时间
//                .build();

    }

    private Request createLlmRequest(String urlString, Boolean streamFlag, String content) {
        return createLlmRequest(urlString, streamFlag, content, null);
    }

    /**
     * 创建大模型数据源连接http请求
     * @param urlString
     * @param streamFlag 是否流式
     * @param content 格式：[{\"role\":\"user\",\"content\":\"" + content + "\"}]
     * @return
     */
    private Request createLlmRequest(String urlString, Boolean streamFlag, String content, String tools) {
        try {
            //默认为非流式
            if (streamFlag == null) {
                streamFlag = false;
            }

            // 构建请求体，判断参数是否为空
            StringBuilder requestBodyBuilder = new StringBuilder();
            requestBodyBuilder.append("{\"stream\": ").append(streamFlag).append(", ");
            if (StrUtil.isNotEmpty(customParam.getTemperature())) {
                requestBodyBuilder.append("\"temperature\": ").append(customParam.getTemperature()).append(", ");
            }
            if (StrUtil.isNotEmpty(customParam.getTopP())) {
                requestBodyBuilder.append("\"top_p\": ").append(customParam.getTopP()).append(", ");
            }
            if (StrUtil.isNotEmpty(customParam.getMaxTokens())) {
                requestBodyBuilder.append("\"max_tokens\": ").append(customParam.getMaxTokens()).append(", ");
            }
            if (null != tools) {
                requestBodyBuilder.append("\"tools\": ").append(tools).append(", ");
            }
            requestBodyBuilder.append("\"model\": \"").append(customParam.getModel()).append("\", ");
            requestBodyBuilder.append("\"messages\": ").append(content).append("}");

            String requestBody = requestBodyBuilder.toString();
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(requestBody, mediaType);
//            log.info("请求大模型的数据= {}", requestBody);

            return new Request.Builder()
                    .url(urlString)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", customParam.getSecretKey())
                    .build();
        } catch (Exception e) {
            log.error("createLlmRequest error,e={}", e);
            throw new RuntimeException(e);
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
            //RequestBody body = RequestBody.create(jsonObject.toJSONString(), mediaType);
            RequestBody body = RequestBody.create(objectMapper.writeValueAsString(jsonObject), mediaType);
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
     * 构建大模型请求url
     * @param host
     * @param port
     * @param path
     * @return
     */
    private String buildChatUrlString(String host, Integer port, String path) {
        String baseUrl;
        // 判断是否以http://或https://开头，没有时默认使用http协议
        if (host.startsWith("http://") || host.startsWith("https://")) {
            baseUrl = host;
        } else {
            baseUrl = "http://" + host;
        }
        // 判断端口是否为空
        if (port == null) {
            return String.format("%s/%s", baseUrl, path);
        } else {
            return String.format("%s:%d/%s", baseUrl, port, path);
        }
    }

    /**
     * 会话-非流式
     * @param content
     * @return
     */
    public String chatNoStream(String content) {
        JSONObject jsonObject;

        String chatUrlString;
        String host = customParam.getHost();
        Integer port = customParam.getPort();
        String path = customParam.getPath();
        chatUrlString = buildChatUrlString(host, port, path);
        System.out.println(chatUrlString);

        //当前用户提问
//        String currentUserContent = "{\"role\":\"user\",\"content\":\"" + content + "\"}";
        Request request = createLlmRequest(chatUrlString, false, content);
        if (request == null) {
            log.error("创建llm请求失败");
            return null;
        }
        try (Response response = OkHttpClients.getClient().newCall(request).execute()) {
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
//            return "请求处理异常";
            throw new RuntimeException(e);
        }
    }

    /**
     * 会话-非流式
     * @param content
     * @return
     */
    public JSONObject chatNoStreamOrigin(String content, String tools) {
        JSONObject jsonObject;

        String chatUrlString;
        String host = customParam.getHost();
        Integer port = customParam.getPort();
        String path = customParam.getPath();
        chatUrlString = buildChatUrlString(host, port, path);

        //当前用户提问
//        String currentUserContent = "{\"role\":\"user\",\"content\":\"" + content + "\"}";
        Request request = createLlmRequest(chatUrlString, false, content, tools);
        if (request == null) {
            log.error("创建llm请求失败");
            return null;
        }
        try (Response response = OkHttpClients.getClient().newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                jsonObject = JSONObject.parseObject(responseBody);
                return jsonObject;
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("okHttpClient请求大模型异常,", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 会话-流式
     * @param content
     * @return
     */
    public Flux<String> chatStream(String content) {
        String chatUrlString;
        String host = customParam.getHost();
        Integer port = customParam.getPort();
        String path = customParam.getPath();
        chatUrlString = buildChatUrlString(host, port, path);

        //当前用户提问
//        String currentUserContent = "{\"role\":\"user\",\"content\":\"" + content + "\"}";
        Request request = createLlmRequest(chatUrlString, true, content);
        if (request == null) {
            return Flux.error(new RuntimeException("创建llm请求失败"));
        }
        //创建流式响应
        return Flux.create(sink -> {
            try (Response response = OkHttpClients.getClient().newCall(request).execute()) {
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