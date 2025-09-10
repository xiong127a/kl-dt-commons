package com.zb.kl.kldtskeleton.skeleton;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.skeleton.agent.AIAgent;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * @Author: wyt
 * @CreateTime: 2025-08-27  18:17
 * @Description: TODO
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "TextExtract", name = "文本抽取", description = "文本抽取")
public class TextExtract extends AIAgent {
    @KLServiceDefinition(code = "extractEntitiesAndRelations", name = "提取实体和关系", description = "从文本中提取实体和关系")
    @KLServiceResult(code = "result", name = "执行结果", description = "向量结果", dataType = "NOTHING")
    public void extractEntitiesAndRelations(@KLServiceParameter(code = "text", name = "文本数组", description = "文本字符串数组", dataType = "STRING_ARRAY", extraInfos = {"isRequired:true"}) List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "text is null");
        }
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if (storeInfo == null) {
            throw new StatusCodeException(StatusCode.E_LACK_PARAMS, "LocalStoreInfo is null");
        }
        DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(storeInfo.getEntityCode());
        if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
            throw new StatusCodeException(StatusCode.E_INVALID_PARAM, "Configuration is null");
        }
        JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());

        if (!settingInfo.has("prompt") || settingInfo.getJSONArray("prompt").isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("该实体[%s] 没有prompt节点", ThreadLocalUtil.getEntityCode()));
        }
        JSONObject jsonPrompt = settingInfo.getJSONArray("prompt").getJSONObject(0);
        String systemPrompt = jsonPrompt.getString("systemPrompt");

        String llmCode = settingInfo.getJSONArray("datasource").getJSONObject(0).getString("vllmDatasource");

        DigitalSystem<?, ?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            throw StatusCodeException.error(StatusCode.E_NOT_FOUND, String.format("数据源实例[id=%s]不存在，请检查数据源实例初始化逻辑", llmCode));
        }

        int size = texts.size();
        List<CompletableFuture<String>> futures = new ArrayList<>(size);
        for (String text : texts) {
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> processSingleText(text, systemPrompt, llmDigitalSystem));
            futures.add(future);
        }
        // 添加超时控制避免无限等待
        try {
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0])
            );
            // 设置超时时间，避免长时间阻塞
            allFutures.get(300, TimeUnit.SECONDS);
            // 获取所有结果
            List<String> results = futures.stream()
                    .map(CompletableFuture::join) // 此时不会阻塞，因为所有任务已完成
                    .toList();
            System.out.println("Results: " + results);
        } catch (TimeoutException e) {
            log.error("任务执行超时");
            throw StatusCodeException.error(StatusCode.E_REQUEST_TIMEOUT, "任务执行超时");
        } catch (Exception e) {
            log.error("任务执行异常", e);
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "任务执行异常", e);
        }
    }

    public String processSingleText(String text, String systemPrompt, DigitalSystem<?, ?> llmDigitalSystem) {
        List<Message> requestLlmMessages = new ArrayList<>();
        requestLlmMessages.add(new Message().setRole("system").setContent(systemPrompt));
        requestLlmMessages.add(new Message().setRole("user").setContent(text));
        KVCollection params = new KVCollection();
        try {
            params.setStringValue("content", JSON.toJSONString(requestLlmMessages));
            DataSet dataSet = (DataSet) llmDigitalSystem.executeService("chatNoStreamOrigin", params);
            if (null == dataSet.getFirstRow() || dataSet.getFirstRow().isEmpty()) {
                log.error("AIAgent思考出错，大模型返回数据为空\\n");
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "AIAgent思考出错，大模型返回数据为空");
            }

            Object value = dataSet.getFirstRow().getValue("result");
            if (value == null) {
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回结果字段为空");
            }
            JSONObject llmResponseJSON = JSONUtilities.readJSON(value.toString());
            log.info("大模型返回数据{}", llmResponseJSON.toString());

            JSONObject choice = llmResponseJSON.optJSONArray("choices")
                    .optJSONObject(0);
            if (choice == null) { // 新增choice校验
                throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "大模型返回choice格式异常");
            }

            JSONObject messageJSONObject = choice.optJSONObject("message");
            String content = messageJSONObject.optString("content");
            // 去掉```xml及其以后得内容
            String qaContent;
            if (!content.contains("```xml")) {
                qaContent = content;
            } else {
                qaContent = content.substring(0, content.indexOf("```xml"));
            }
            System.out.println(qaContent);
            return qaContent;
        } catch (Exception e) {
            log.error("处理文本时出错: {}", text, e);
            throw new RuntimeException(e);
        }
    }
}
