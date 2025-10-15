package com.zb.kl.kldtskeleton.skeleton.agent;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import com.github.houbb.sensitive.word.core.SensitiveWordHelper;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.entity.LLMKnowledgeTraceability;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtppp.manticoresearch.EmbeddingSearchService;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.tool.Memory;
import com.zb.kl.kldtskeleton.llm.tool.QASingle;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.mapper.LLMKnowledgeTraceabilityMapper;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.skeleton.KnowledgeBase;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: wyt
 * @CreateTime: 2025-09-24  10:11
 * @Description: TODO
 */
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "RAGAgent", name = "知识问答", description = "知识问答")
public class RAGAgent extends AIAgent{

    private static final DigitalTwinEntityMapper entityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    private static final EmbeddingSearchService searchService = SpringContextUtil.getBean(EmbeddingSearchService.class);
    private static final LLMKnowledgeTraceabilityMapper traceabilityMapper = SpringContextUtil.getBean(LLMKnowledgeTraceabilityMapper.class);

    @KLServiceDefinition(code = "executeRAGTask", name = "流式RAG", description = "流式RAG", category = CategoryType.AGENT)
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeRAGTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "taskId", name = "任务id", description = "任务id", dataType = "STRING", extraInfos = {"isRequired:false"}) String taskId,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）",
                    dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity) {
        log.info("执行任务:task={} taskId={} userId={} sessionId={} historicalQuantity={}", task, taskId, userId, sessionId, historicalQuantity);

        // 创建支持多播和背压缓冲的 Sink
        Sinks.Many<String> eventSink = Sinks.many()
                .multicast()    // 多播：一个事件可以被多个订阅者接收
                .onBackpressureBuffer(100);    // 背压：缓冲区最多 100 条，防止 OOM
        AgentState agentState = agentStateMap.get(sessionId);
        if (null != agentState && !AgentState.IDLE.equals(agentState)) {
            eventSink.tryEmitNext("智能体状态非空闲，请稍后再试\\n");
            eventSink.tryEmitComplete();
            return eventSink.asFlux();
        }

        final LocalStoreInfo localStoreInfo = ThreadLocalUtil.getLocalStoreInfo();
        if (localStoreInfo == null) {
            return interruptExecutionReturn(sessionId, eventSink, "引擎模块运行时数据不完整\\n");
        }
        DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(localStoreInfo.getEntityCode());
        if (configuration == null || StringUtils.isBlank(configuration.getConfigInfo())) {
            return interruptExecutionReturn(sessionId, eventSink, "当前智能体的配置为空，请编辑保存该智能体的配置信息。\\n");
        }
        JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());

        JSONArray datasource;
        // VLLM数据源
        if (!settingInfo.has("datasource") || (datasource = settingInfo.getJSONArray("datasource")).isEmpty()) {
            return interruptExecutionReturn(sessionId, eventSink, "请选择大模型并保存当前配置");
        }
        if (!datasource.getJSONObject(0).has("vllmDatasource")) {
            return interruptExecutionReturn(sessionId, eventSink, "请选择大模型并保存当前配置");
        }
        String llmCode = datasource.getJSONObject(0).getString("vllmDatasource");
        DigitalSystem<?, ?> llmDigitalSystem = DigitalSystemManager.getInstance().getEntity(llmCode);
        if (llmDigitalSystem == null) {
            return interruptExecutionReturn(sessionId, eventSink, String.format("数据源实例[id=%s]不存在，请检查数据源实例初始化逻辑", llmCode));
        }
        // 短期记忆
        if(settingInfo.has("shortTermMemory") && !settingInfo.getJSONArray("shortTermMemory").isEmpty()){
            JSONObject shortTermMemory = settingInfo.getJSONArray("shortTermMemory").getJSONObject(0);
            if(shortTermMemory.has("switch") && shortTermMemory.getBoolean("switch")){
                if(shortTermMemory.has("maxTokenNum")){
                    Integer maxTokenNum = shortTermMemory.getInt("maxTokenNum");
                }
                // 携带上下文轮数
                if(shortTermMemory.has("contextRoundsNum")){
                    historicalQuantity = shortTermMemory.getInt("contextRoundsNum");
                }
            }
        }
        // 知识库召回
        RecallResult recallResult = textRecall(settingInfo, sessionId, eventSink, task);
        if(recallResult != null && recallResult.flux != null){
            return recallResult.flux;
        }

        Integer finalHistoricalQuantity = historicalQuantity;
        executorService.execute(() -> {
            // 智能体执行
            processRAGRequest(eventSink, userId, sessionId, task, taskId, settingInfo, finalHistoricalQuantity, llmCode, localStoreInfo, recallResult);
        });


        return eventSink.asFlux();

    }

    /**
     * 文本召回
     * @param settingInfo 配置信息
     * @param sessionId 会话id
     * @param eventSink  sink
     * @param task 用户问题
     */
    private RecallResult textRecall(JSONObject settingInfo, String sessionId, Sinks.Many<String> eventSink, String task){
        // 知识库
        if(settingInfo.has("knowledgeBase") && !settingInfo.getJSONArray("knowledgeBase").isEmpty()){
            JSONObject knowledgeBase = settingInfo.getJSONArray("knowledgeBase").getJSONObject(0);
            if(knowledgeBase.has("knowledgeBaseArray")){
                String knowledgeBaseArray = knowledgeBase.getString("knowledgeBaseArray");
                if(!knowledgeBaseArray.isEmpty()){
                    // 使用逗号分割获取实体数组
                    List<String> knowledgeBaseArrayList = StrUtil.split(knowledgeBaseArray, ",");
                    // 根据实体code获取实体列表
                    LambdaQueryWrapper<DigitalTwinEntity> qw = new LambdaQueryWrapper<>();
                    qw.in(DigitalTwinEntity::getEntityCode, knowledgeBaseArrayList);
                    List<DigitalTwinEntity> digitalTwinEntities = entityMapper.selectList(qw);
                    if(digitalTwinEntities.isEmpty()){
                        return new RecallResult(interruptExecutionReturn(sessionId, eventSink, knowledgeBaseArray+" 知识库不存在"), null);
                    }
                    // 获取知识库实例对象
                    DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity("KnowledgeBase");
                    if (null == digitalTwin) {
                        log.error("知识库本体 KnowledgeBase 未初始化");
                        return new RecallResult(interruptExecutionReturn(sessionId, eventSink, "知识库本体 KnowledgeBase 未初始化"), null);
                    }
                    KnowledgeBase knowledgeBaseTwin = (KnowledgeBase) digitalTwin;
                    // 所有知识库召回结果
                    List<String> dataSets = new ArrayList<>();
                    // 遍历所有知识库
                    for (DigitalTwinEntity entity : digitalTwinEntities) {
                        LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                                .abilityCode(entity.getAbilityCode() != null ? entity.getAbilityCode() : ThreadLocalUtil.getAbilityCode())
                                .twinCode("KnowledgeBase")
                                .entityCode(entity.getEntityCode())
                                /* TODO: 实体数据id 在新的产品设计中 将弃用  暂时使用twinCode代替*/
                                .entityDataId(entity.getEntityCode())
                                .build();
                        try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
                            // 根据用户问题 知识召回
                            DataSet dataSet = knowledgeBaseTwin.retrieve(task, false);
                            if (null == dataSet.getFirstRow() || dataSet.getFirstRow().isEmpty()) {
                                log.error("{} 知识召回 结果为null ", entity.getEntityCode());
                                continue;
                            }
                            dataSet.getData().forEach(row -> {
                                JSONObject rowJSON = new JSONObject();
                                rowJSON.put("code", row.getValue("code"));
                                rowJSON.put("chunk_text", row.getValue("chunk_text"));
                                rowJSON.put("full_text_entity_code", row.getValue("full_text_entity_code"));
                                dataSets.add(rowJSON.toString());
                            });
                        }catch (Exception e){
                            log.error("知识库添加失败", e);
                        }
                    }
                    if(!dataSets.isEmpty()){
                        // 重排序
                        String result = searchService.getReranker(task, dataSets);
                        log.info("知识库 重排序结果：{}", result);
                        JSONObject resJson = new JSONObject( result);
                        if(resJson.has("results")){
                            // 将JSONArray转换为List进行排序
                            List<JSONObject> resultsList = new ArrayList<>();
                            JSONArray array = resJson.getJSONArray("results");
                            for (int i = 0; i < array.length(); i++) {
                                JSONObject d = array.getJSONObject(i);
                                resultsList.add(d);
                            }

                            // 使用Stream API排序，按relevance_score（评分）降序排列（最大的在第一个）
                            resultsList = resultsList.stream()
                                    .filter(j -> j.getDouble("relevance_score") > 0.5)
                                    .sorted(Comparator.comparingDouble((JSONObject j) -> j.getDouble("relevance_score")).reversed())
                                    .toList();
                            return new RecallResult(null, resultsList);
                        }
                    }
                }
            }
        }
        return null;
    }

    private record RecallResult(Flux<String> flux, List<JSONObject> resultsList){}

    /**
     * 处理大模型请求
     * @param eventSink 输出流
     * @param userId 用户id
     * @param sessionId 会话id
     * @param task 用户问题
     * @param settingInfo 配置信息
     * @param historicalQuantity 请求大模型时，携带的会话历史记录数量
     * @param llmCode 数据源code
     * @param localStoreInfo 本地存储信息
     */
    private void processRAGRequest(Sinks.Many<String> eventSink, String userId, String sessionId, String task, String taskId,
                                  JSONObject settingInfo, Integer historicalQuantity, String llmCode, LocalStoreInfo localStoreInfo, RecallResult recallResult){
        eventSink.tryEmitNext("开始处理您的任务...\\n");
//            setSessionThreadMap(sessionId);

        QASingle qaSingle = new QASingle();
        Memory memory = memoryMap.computeIfAbsent(userId, k -> new Memory());
        // 获取历史会话记录
        List<QASingle> historyMemory = memory.getQASingles(sessionId, tsdbPersistence);
        agentStateMap.put(sessionId, AgentState.RUNNING);

        if(!AgentState.FINISHED.equals(agentStateMap.get(sessionId))){
            // 当前用户问题
            qaSingle.addMessage(new Message().setRole("user").setContent(task));
        }

        List<Message> requestLlmMessages = new ArrayList<>();
        // 获取系统提示词
        if (settingInfo.has("prompt") && settingInfo.getJSONArray("prompt").getJSONObject(0).has("systemPrompt")) {
            // 添加系统提示词到 requestLlmMessages
            String systemPrompt = settingInfo.getJSONArray("prompt").getJSONObject(0).getString("systemPrompt");
            // 系统提示词中添加知识库
            if(recallResult != null && recallResult.resultsList != null && !recallResult.resultsList.isEmpty()){
                StringBuilder sb = new StringBuilder(systemPrompt);
                sb.append("\n\n以下是与用户问题相关的知识库内容，请在回答中优先参考和引用这些信息：\n");
                for (int i = 0; i < recallResult.resultsList.size(); i++) {
                    JSONObject j = recallResult.resultsList.get(i);
                    if(j.has("document")){
                        JSONObject document = j.getJSONObject("document");
                        if(document.has("text")){
                            String strText = document.getString("text");
                            JSONObject documentText = new JSONObject(strText);
                            sb.append("知识点").append((i + 1)).append(": ").append(documentText.getString("chunk_text")).append("\n");
                        }
                    }
                }
                sb.append("\n请基于以上知识库内容回答用户问题。\n");
                systemPrompt = sb.toString();
            }

            // 系统提示词上加上 禁止输出内容中出现敏感词
            if(settingInfo.has("contentReview") && !settingInfo.getJSONArray("contentReview").isEmpty()){
                JSONObject contentReview = settingInfo.getJSONArray("contentReview").getJSONObject(0);
                if(contentReview.has("contentReviewArray")){
                    String contentReviewArray = contentReview.getString("contentReviewArray");
                    List<String> sensitiveWords = StrUtil.split(contentReviewArray, ",");
                    if(!sensitiveWords.isEmpty()){
                        systemPrompt = systemPrompt + "\n\n" + "请勿输出内容中出现以下敏感词：" + sensitiveWords.stream().map(s -> "\"" + s + "\"").collect(Collectors.joining(","));
                    }
                }
            }
            systemPrompt += "\n\n请在回答中保持适当的段落分隔和格式，使用换行符来组织内容。";
            Message sysMessage = new Message().setRole("system").setContent(systemPrompt);
            requestLlmMessages.add(BeanUtil.copyProperties(sysMessage, Message.class));
        }

        // 需要携带历史记录
        if (!historyMemory.isEmpty() && null != historicalQuantity && historicalQuantity > 0) {
            // 从history列表中获取最后historicalQuantity个元素组成的子列表，并添加到requestLlmMessages列表中
            historyMemory.subList(Math.max(historyMemory.size() - historicalQuantity, 0), historyMemory.size())
                    .forEach(qa -> requestLlmMessages.addAll(BeanUtil.copyToList(qa.getMessages(), Message.class)));
        }
        // 添加当前用户问题
        requestLlmMessages.addAll(qaSingle.getMessages());

        // 使用 doOnNext 处理每个元素
        StringBuilder sb = new StringBuilder();
        try {
            ThreadLocalUtil.setLocalStoreInfo(localStoreInfo);
            // rag任务 大模型异步执行
            KVCollection params = new KVCollection();
            params.setStringValue("content", JSON.toJSONString(requestLlmMessages));

            Flux<String> fluxResult = (Flux<String>) DigitalSystemManager.getInstance().getEntity(llmCode).executeService("chatStream", params);

            // 桥接：将 fluxResult 输出转发到 eventSink
            fluxResult
                    .doOnNext(data -> {
                        sb.append( data);
                        data = data.replace("\r\n", "\\n").replace("\n", "\\n");
                        // 每当 fluxResult 发出一个数据，就通过 eventSink 发出
                        Sinks.EmitResult result = eventSink.tryEmitNext(data);
                        log.info("eventSink emit: {}, data: {}", result, data);
                    })
                    .doOnError(eventSink::tryEmitError)
                    .doOnComplete(eventSink::tryEmitComplete)
                    .subscribe();
            if (!sb.isEmpty()) {
                String qaContent = sb.toString();
                System.out.println(qaContent);
                qaSingle.addMessage(new Message().setRole("assistant").setContent(qaContent));
            }
            this.setSessionState(sessionId, AgentState.FINISHED);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            if(StrUtil.isNotEmpty(taskId)){
                DateTime dateTime = DateUtil.date();
                LambdaQueryWrapper<LLMKnowledgeTraceability> query = new LambdaQueryWrapper<>();
                query.eq(LLMKnowledgeTraceability::getTaskId, taskId);
                Long count = traceabilityMapper.selectCount( query);
                if(count <= 0L){
                    LLMKnowledgeTraceability traceability = new LLMKnowledgeTraceability();
                    traceability.setId(String.valueOf(idWorker.nextId()))
                            .setEntityCode(ThreadLocalUtil.getEntityCode())
                            .setTwinCode(ThreadLocalUtil.getTwinCode())
                            .setUserId(userId)
                            .setSessionId(sessionId)
                            .setTaskId(taskId)
                            .setUserQuestion(task)
                            .setCreateTime(dateTime)
                            .setUpdateTime(dateTime);
                    if(recallResult != null && recallResult.resultsList != null && !recallResult.resultsList.isEmpty()){
                        traceability.setTraceability(JSON.toJSONString(recallResult.resultsList));
                    }
                    traceabilityMapper.insert(traceability);
                }
            }
            agentStateMap.put(sessionId, AgentState.IDLE);
            saveLlmChatMapper(task, userId, sessionId, qaSingle);
            saveLlmChatTsdb(sessionId, qaSingle);
            memory.addQA(sessionId, qaSingle);
            ThreadLocalUtil.clear();

            eventSink.tryEmitNext("任务处理结束。\\n");
            eventSink.tryEmitComplete();
        }
    }

}
