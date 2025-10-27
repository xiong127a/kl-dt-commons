package com.zb.kl.kldtskeleton.skeleton.agent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zb.kl.kldtcommons.common.AIConstant;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.a2a.core.AgentInvoker;
import com.zb.kl.kldtmetadata.a2a.core.StreamData;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.A2AProtocolProxy;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.a2a.spec.*;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.zb.kl.kldtskeleton.service.ICallToolAbleAgent.log;

/**
 * @date 2025/5/13 14:34
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Component
public class AIAgentInvoker implements AgentInvoker {
    private static final ObjectMapper objectMapper;
    @Resource
    private IgniteCacheAble igniteCacheAble;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public Mono<List<Artifact>> invoke(SendMessageRequest request, String abilityCode, String entityCode, String userId, String satoken) {
        List<String> lineage = igniteCacheAble.getHashValue(Constant.ENTITY_BASE_INFO_PRE + entityCode, "lineage");
        String twinCode = lineage.get(lineage.size() - 1);
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);

        try {
            KVCollection kvCollection = new KVCollection();
            kvCollection.put("task", new BasicString(objectMapper.writeValueAsString(request)));
            kvCollection.put("userId", new BasicString(userId));
            kvCollection.put("sessionId", new BasicString(request.getParams().message().getContextId()));
            kvCollection.put("satoken", new BasicString(satoken));
            kvCollection.put("agentEntityCode", new BasicString(entityCode));

            String executeTaskBlock = "executeTaskBlock";
            ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                    .abilityCode(abilityCode)
                    .twinCode(twinCode)
                    .entityCode(entityCode)
                    .serviceCode(executeTaskBlock)
                    .build());

            Mono<String> executeResult = (Mono<String>) digitalTwin.executeService(executeTaskBlock, kvCollection);
            return executeResult.map(text -> {
                Artifact artifact = new Artifact.Builder().name("answer").parts(List.of(new TextPart(text))).build();
                return List.of(artifact);
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            ThreadLocalUtil.clear();
        }

    }

    @Override
    public Flux<?> invokeStream(SendStreamingMessageRequest request, String abilityCode, String entityCode, String userId, String satoken) {
        List<String> lineage = igniteCacheAble.getHashValue(Constant.ENTITY_BASE_INFO_PRE + entityCode, "lineage");
        String twinCode = lineage.get(lineage.size() - 1);
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);

        try {
            KVCollection kvCollection = new KVCollection();
            // 如果是 CollaborativePlanningAgent 跟 A2AProtocolProxy 时，则直接传task
            if (digitalTwin instanceof CollaborativePlanningAgent || digitalTwin instanceof A2AProtocolProxy<?, ?>) {
                kvCollection.put("task", new BasicString(objectMapper.writeValueAsString(request)));
            } else {
                kvCollection.put("task", new BasicString(extractUserQuery(request.getParams())));
            }
            kvCollection.put("userId", new BasicString(userId));
            String contextId = request.getParams().message().getContextId();
            kvCollection.put("sessionId", new BasicString(contextId));
            kvCollection.put("satoken", new BasicString(satoken));
            kvCollection.put("agentEntityCode", new BasicString(entityCode));

            String executeTask = "executeTask";
            ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                    .abilityCode(abilityCode)
                    .twinCode(twinCode)
                    .entityCode(entityCode)
                    .serviceCode(executeTask)
                    .build());

            Flux<String> executeResult = (Flux<String>) digitalTwin.executeService(executeTask, kvCollection);
            return executeResult.map(text -> {
                        try {
                            // 过滤掉调用内部子智能体AIAgent时，执行结果中的部分中间步骤输出，只留思考及结果
                            if (ignore(text)) {
                                return "FILTERED";
                            }

                            return objectMapper.<SendStreamingMessageResponse>readValue(text, new TypeReference<>() {
                            });
                        } catch (Exception e) {
                            // 规划智能体、通过平台构建的子智能体输出数据，需要处理成A2A协议格式
                            log.info("非外部智能体输出数据[{}]，处理成A2A协议格式返回", text);
                        }

                        Artifact artifact;
                        // 处理规划智能体请求大模型返回数据（协同规划智能体）
                        String flag = "AIAgent 的思考:<think>\\n";
                        if (text.contains("<think>\n") && text.contains("\n</think>\n\n")) {
                            // 处理外部子智能体非流式思考结果
                            Part<?> dataPart = new DataPart(Map.of("llm",
                                    Map.of("role", "assistant", "reasoning_content",
                                            text.substring(text.indexOf("<think>\n") + "<think>\n".length(), text.indexOf("\n</think>\n\n")),
                                            "content", text.substring(text.indexOf("\n</think>\n\n") + "\n</think>\n\n".length()))));

                            artifact = new Artifact.Builder().artifactId(UUID.randomUUID().toString())
                                    .parts(dataPart)
                                    .build();
                        } else if (text.contains(flag) && text.contains("\\n</think>\\n\\n")) {
                            // 处理内部子智能体请求大模型结果（通过平台构建的子智能体）
                            Part<?> dataPart = new DataPart(Map.of("llm",
                                    Map.of("role", "assistant", "reasoning_content",
                                            text.substring(text.indexOf(flag) + flag.length(), text.indexOf("\\n</think>\\n\\n")),
                                            "content", "")));

                            artifact = new Artifact.Builder().artifactId(UUID.randomUUID().toString())
                                    .parts(dataPart)
                                    .build();
                        } else {
                            if (text.startsWith(AIConstant.PARAGRAPH)) {
                                artifact = new Artifact.Builder().artifactId(UUID.randomUUID().toString())
                                        .parts(new TextPart(text.substring(AIConstant.PARAGRAPH.length())))
                                        .metadata(Map.of("paragraph", "title"))
                                        .build();
                            } else {
                                artifact = getArtifact(text);
                            }
                        }

                        return StreamData.builder()
                                .artifact(artifact)
                                .endStream(false)
                                .build();
                    })
                    // append last StreamData to complete flux 返回时不需要这些数据
                    .concatWithValues(
                            StreamData.builder()
                                    .state(TaskState.COMPLETED)
                                    .endStream(true)
                                    .build()
                    );
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            ThreadLocalUtil.clear();
        }
    }

    private static Artifact getArtifact(String text) {
        Artifact artifact;
        try {
            // 兼容文生图、思维导图的产物格式
            Map<String, String> map = objectMapper.readValue(text, new TypeReference<>() {
            });

            String name = map.get("name");
            FileWithUri file;
            FilePart filePart;
            if (name.endsWith(".png")) {
                file = new FileWithUri(MediaType.IMAGE_PNG_VALUE, name, map.get("url"));
                filePart = new FilePart(file);
            } else {
                file = new FileWithUri(MediaType.TEXT_MARKDOWN_VALUE, name, map.get("url"));
                filePart = new FilePart(file, Map.of("displaytype", "mindmap"));
            }
            artifact = new Artifact.Builder().artifactId(UUID.randomUUID().toString())
                    .parts(filePart)
                    .build();
        } catch (JsonProcessingException e) {
            log.warn("非文生图、思维导图数据[{}]，处理成A2A协议中textPart格式返回", text);

            // 非文生图、思维导图的产物格式
            artifact = new Artifact.Builder().artifactId(UUID.randomUUID().toString())
                    .parts(new TextPart(text))
                    .build();
        }
        return artifact;
    }

    private boolean ignore(String text) {
        if (text.startsWith("开始处理您的任务") || text.startsWith("AIAgent选择了1个工具，工具准备中：")
                || text.startsWith("* `") || text.startsWith("* 激活本体工具 `") || text.startsWith("任务处理结束。")) {
            log.warn("忽略无用的输出[{}]", text);
            return true;
        }
        return false;
    }

    @Override
    public Boolean cancelTask(CancelTaskRequest request, String abilityCode, String entityCode, String userId) {
        KVCollection kvCollection = new KVCollection();
        kvCollection.put("taskId", new BasicString(request.getId().toString()));
        kvCollection.put("sessionId", new BasicString(request.getId().toString()));

        try {
            List<String> lineage = igniteCacheAble.getHashValue(Constant.ENTITY_BASE_INFO_PRE + entityCode, "lineage");
            String twinCode = lineage.get(lineage.size() - 1);
            DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);

            Object cancelTaskResult = digitalTwin.executeService("cancelTask", kvCollection);

            return (Boolean) cancelTaskResult;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
