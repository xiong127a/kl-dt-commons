package com.zb.kl.kldtmetadata.a2a.core;

import com.zb.kl.kldtmetadata.a2a.domain.entity.Artifact;
import com.zb.kl.kldtmetadata.a2a.domain.entity.Part;
import com.zb.kl.kldtmetadata.a2a.domain.entity.TaskSendParams;
import com.zb.kl.kldtmetadata.a2a.domain.entity.TextPart;
import com.zb.kl.kldtmetadata.a2a.domain.message.CancelTaskRequest;
import com.zb.kl.kldtmetadata.a2a.domain.message.SendTaskRequest;
import com.zb.kl.kldtmetadata.a2a.domain.message.SendTaskStreamingRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 
 * @date 2025/4/30 22:43
 * @desc agent invoker, used by TaskManager eg. InMemoryTaskManager
 */
public interface AgentInvoker {

    /**
     * agent支持的输出模�?
     *
     * @return 为空表示输出模式不限�?
     */
    default List<String> acceptOutputModes() {
        return List.of();
    }

    /**
     * 设置 默认返回任务快照历史数量
     *
     * @return 默认返回任务快照历史数量
     */
    default int returnTaskHistoryNum() {
        return 5;
    }

    /**
     * invoke agent: agent will handle request and return Artifact list
     *
     * @param request     SendTaskRequest
     * @param abilityCode
     * @param entityCode
     * @param userId
     * @return Artifact list
     */
    Mono<List<Artifact>> invoke(SendTaskRequest request, String abilityCode, String entityCode, String userId);

    /**
     * invoke agent: agent will handle request and return StreamData one by one
     *
     * @param request     SendTaskStreamingRequest
     * @param abilityCode
     * @param entityCode
     * @param userId
     * @return flux StreamData
     */
    Flux<StreamData> invokeStream(SendTaskStreamingRequest request, String abilityCode, String entityCode, String userId);

    Boolean cancelTask(CancelTaskRequest cancelTaskRequest);

    default String extractUserQuery(TaskSendParams ps) {
        List<Part> parts = ps.getMessage().getParts();
        return parts.stream()
                .filter(p -> p instanceof TextPart)
                .map(p -> ((TextPart) p).getText())
                .collect(Collectors.joining("\n"));
    }
}
