package com.zb.kl.kldtskeleton.skeleton.agent;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zb.kl.kldtmetadata.a2a.core.AgentInvoker;
import com.zb.kl.kldtmetadata.a2a.core.StreamData;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.a2a.spec.*;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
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
    private final String collaborativePlanningAgent = "CollaborativePlanningAgent";
    private static final ObjectMapper objectMapper;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public Mono<List<Artifact>> invoke(SendMessageRequest request, String abilityCode, String entityCode, String userId) {
        String userQuery = this.extractUserQuery(request.getParams());

        DigitalTwin aiAgent = DigitalTwinManager.getInstance().getEntity(collaborativePlanningAgent);

        KVCollection kvCollection = new KVCollection();
        kvCollection.put("task", new BasicString(userQuery));
        kvCollection.put("userId", new BasicString(userId));
//        kvCollection.put("sessionId", new BasicString(request.getParams().getSessionId()));
        kvCollection.put("sessionId", new BasicString(request.getId().toString()));


        try {
            String executeTaskBlock = "executeTaskBlock";
            ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                    .abilityCode(abilityCode)
                    .twinCode(collaborativePlanningAgent)
                    .entityCode(entityCode)
                    .serviceCode(executeTaskBlock)
                    .build());

            Mono<String> executeResult = (Mono<String>) aiAgent.executeService(executeTaskBlock, kvCollection);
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
    public Flux<?> invokeStream(SendStreamingMessageRequest request, String abilityCode, String entityCode, String userId) {
        String userQuery = this.extractUserQuery(request.getParams());

        DigitalTwin aiAgent = DigitalTwinManager.getInstance().getEntity(collaborativePlanningAgent);

        KVCollection kvCollection = new KVCollection();
        kvCollection.put("task", new BasicString(userQuery));
        kvCollection.put("userId", new BasicString(userId));
//        kvCollection.put("sessionId", new BasicString(request.getParams().getSessionId()));
        kvCollection.put("sessionId", new BasicString(request.getId().toString()));
        kvCollection.put("taskId", new BasicString(request.getParams().message().getTaskId()));

        try {
            String executeTask = "executeTask";
            ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                    .abilityCode(abilityCode)
                    .twinCode(collaborativePlanningAgent)
                    .entityCode(entityCode)
                    .serviceCode(executeTask)
                    .build());

            Flux<String> executeResult = (Flux<String>) aiAgent.executeService(executeTask, kvCollection);
            return executeResult.map(text -> {
                        try {
                            return objectMapper.<SendStreamingMessageResponse>readValue(text, new TypeReference<>() {
                            });
                        } catch (Exception e) {
                            log.info("非子智能体数据，处理成A2A协议格式返回");
                        }

                        Message message = new Message.Builder()
                                .role(Message.Role.AGENT)
                                .parts(List.of(new TextPart(text)))
                                .contextId(UUID.randomUUID().toString())
                                .build();
                        return StreamData.builder()
                                .state(TaskState.WORKING)
                                .message(message)
                                .endStream(false)
                                .build();
                    })
                    // append last StreamData to complete flux
                    .concatWithValues(StreamData.builder()
                            .state(TaskState.COMPLETED)
                            .message(new Message.Builder()
                                    .role(Message.Role.AGENT)
                                    .parts(List.of(new TextPart("")))
                                    .contextId(UUID.randomUUID().toString())
                                    .build())
                            .endStream(true)
                            .build());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            ThreadLocalUtil.clear();
        }
    }

    @Override
    public Boolean cancelTask(CancelTaskRequest request) {
        KVCollection kvCollection = new KVCollection();
        kvCollection.put("taskId", new BasicString(request.getId().toString()));
        kvCollection.put("sessionId", new BasicString(request.getId().toString()));

        try {
            DigitalTwin aiAgent = DigitalTwinManager.getInstance().getEntity(collaborativePlanningAgent);
            Object cancelTaskResult = aiAgent.executeService("cancelTask", kvCollection);

            return (Boolean) cancelTaskResult;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
