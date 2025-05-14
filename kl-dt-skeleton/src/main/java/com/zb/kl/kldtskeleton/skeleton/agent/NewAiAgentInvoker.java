package com.zb.kl.kldtskeleton.skeleton.agent;

import com.zb.kl.kldtmetadata.a2a.core.AgentInvoker;
import com.zb.kl.kldtmetadata.a2a.core.StreamData;
import com.zb.kl.kldtmetadata.a2a.domain.entity.*;
import com.zb.kl.kldtmetadata.a2a.domain.message.SendTaskRequest;
import com.zb.kl.kldtmetadata.a2a.domain.message.SendTaskStreamingRequest;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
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
public class NewAiAgentInvoker implements AgentInvoker {
    private DigitalTwin newAiAgent;

    @Override
    public Mono<List<Artifact>> invoke(SendTaskRequest request) {
        String userQuery = this.extractUserQuery(request.getParams());
        if (null == newAiAgent) {
            newAiAgent = DigitalTwinManager.getInstance().getEntity("NewAiAgent");
        }

        KVCollection kvCollection = new KVCollection();
        kvCollection.put("task", new BasicString(userQuery));
        kvCollection.put("userId", new BasicString("userid"));
        kvCollection.put("sessionId", new BasicString("sessionId"));

        try {
            Mono<String> executeResult = (Mono<String>) newAiAgent.executeService("executeTaskBlock", kvCollection);
            return executeResult.map(text -> {
                Artifact artifact = Artifact.builder().name("answer").parts(List.of(new TextPart(text))).build();
                return List.of(artifact);
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public Flux<StreamData> invokeStream(SendTaskStreamingRequest request) {
        String userQuery = this.extractUserQuery(request.getParams());
        if (null == newAiAgent) {
            newAiAgent = DigitalTwinManager.getInstance().getEntity("NewAiAgent");
        }

        KVCollection kvCollection = new KVCollection();
        kvCollection.put("task", new BasicString(userQuery));
        kvCollection.put("userId", new BasicString("userid"));
        kvCollection.put("sessionId", new BasicString("sessionId"));

        try {
            Flux<String> executeResult = (Flux<String>) newAiAgent.executeService("executeTask", kvCollection);
            return executeResult .map(text -> {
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
        }

    }
}
