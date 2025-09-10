package com.zb.kl.kldtskeleton.skeleton.agent;

import com.zb.kl.kldtmetadata.a2a.core.AgentInvoker;
import com.zb.kl.kldtmetadata.a2a.core.StreamData;
import com.zb.kl.kldtmetadata.a2a.domain.entity.*;
import com.zb.kl.kldtmetadata.a2a.domain.message.CancelTaskRequest;
import com.zb.kl.kldtmetadata.a2a.domain.message.SendTaskRequest;
import com.zb.kl.kldtmetadata.a2a.domain.message.SendTaskStreamingRequest;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * @date 2025/5/13 14:34
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Component
public class AIAgentInvoker implements AgentInvoker {
    private DigitalTwin aiAgent;
    private final String AIAgent = "AIAgent";

    @Override
    public Mono<List<Artifact>> invoke(SendTaskRequest request, String abilityCode, String entityCode, String userId) {
        String userQuery = this.extractUserQuery(request.getParams());
        if (null == aiAgent) {
            aiAgent = DigitalTwinManager.getInstance().getEntity(AIAgent);
        }

        KVCollection kvCollection = new KVCollection();
        kvCollection.put("task", new BasicString(userQuery));
        kvCollection.put("userId", new BasicString(userId));
        kvCollection.put("sessionId", new BasicString(request.getParams().getSessionId()));

        try {
            String executeTaskBlock = "executeTaskBlock";
            ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                    .abilityCode(abilityCode)
                    .twinCode(AIAgent)
                    .entityCode(entityCode)
                    .serviceCode(executeTaskBlock)
                    .build());

            Mono<String> executeResult = (Mono<String>) aiAgent.executeService(executeTaskBlock, kvCollection);
            return executeResult.map(text -> {
                Artifact artifact = Artifact.builder().name("answer").parts(List.of(new TextPart(text))).build();
                return List.of(artifact);
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            ThreadLocalUtil.clear();
        }

    }

    @Override
    public Flux<StreamData> invokeStream(SendTaskStreamingRequest request, String abilityCode, String entityCode, String userId) {
        String userQuery = this.extractUserQuery(request.getParams());
        if (null == aiAgent) {
            aiAgent = DigitalTwinManager.getInstance().getEntity(AIAgent);
        }

        KVCollection kvCollection = new KVCollection();
        kvCollection.put("task", new BasicString(userQuery));
        kvCollection.put("userId", new BasicString(userId));
        kvCollection.put("sessionId", new BasicString(request.getParams().getSessionId()));

        try {
            String executeTask = "executeTask";
            ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                    .abilityCode(abilityCode)
                    .twinCode(AIAgent)
                    .entityCode(entityCode)
                    .serviceCode(executeTask)
                    .build());

            Flux<String> executeResult = (Flux<String>) aiAgent.executeService(executeTask, kvCollection);
            return executeResult.map(text -> {
                        Message message = Message.builder().role(Role.AGENT).parts(List.of(new TextPart(text))).build();
                        return StreamData.builder().state(TaskState.WORKING).message(message).endStream(false).build();
                    })
                    // append last StreamData to complete flux
                    .concatWithValues(StreamData.builder()
                            .state(TaskState.COMPLETED)
                            .message(Message.builder().role(Role.AGENT).parts(List.of(new TextPart(""))).build())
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
        kvCollection.put("taskId", new BasicString(request.getId()));
        kvCollection.put("sessionId", new BasicString(request.getParams().getId()));

        try {
            Object cancelTaskResult = aiAgent.executeService("cancelTask", kvCollection);

            return (Boolean) cancelTaskResult;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
