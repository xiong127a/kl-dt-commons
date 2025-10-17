package com.zb.kl.kldtmetadata.a2a.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.a2a.server.tasks.TaskStore;
import io.a2a.spec.*;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 *
 * @date 2025/4/30 22:53
 * @desc
 */
@Slf4j
public class InMemoryTaskManager extends AbstractTaskManager {
    public InMemoryTaskManager(TaskStore taskStore, AgentInvoker agentInvoker, A2AChatRecordAble a2AChatRecordAble, ObjectMapper objectMapper) {
        super(taskStore, agentInvoker, a2AChatRecordAble, objectMapper);
    }

    @Override
    public Mono<SendMessageResponse> onSendTask(SendMessageRequest request, String abilityCode, String entityCode, String userId, String satoken) {
        log.info("onSendTask request: {}", request);
        MessageSendParams params = request.getParams();
        // 1. check
        try {
            log.info("智平台收到Agent补充参数处理请求[task={} entityCode={} userId={} satoken={}]", objectMapper.writeValueAsString(request), entityCode, userId, satoken);
        } catch (JsonProcessingException e) {
            log.error("task任务序列化异常", e);
        }
        JSONRPCErrorResponse error = this.validRequest(request);
        if (error != null) {
            return Mono.just(new SendMessageResponse(request.getId(), error.getError()));
        }

        String taskId = params.message().getTaskId();
        // 3. save
        this.saveTask(params);
        this.updateStore(taskId, new TaskStatus(TaskState.WORKING), null);

        // 保存历史会话（A2A格式补充参数）
        try {
            saveHistorySession(objectMapper.writeValueAsString(params), params.message().getContextId(), abilityCode, entityCode, userId, "", 1);
        } catch (JsonProcessingException e) {
            log.error("保存历史记录时，序列化失败", e);
        }

        // 4. agent invoke
        return agentInvoker.invoke(request, abilityCode, entityCode, userId, satoken)
                .map(artifacts -> {
                    // 5. save and notification
                    Task taskCompleted = this.updateStore(taskId, new TaskStatus(TaskState.COMPLETED), artifacts);

                    // 6. return task snapshot
                    MessageSendConfiguration configuration = request.getParams().configuration();
                    if (null == configuration) {
                        Task taskSnapshot = this.appendTaskHistory(taskCompleted, agentInvoker.returnTaskHistoryNum());
                        return new SendMessageResponse(request.getId(), taskSnapshot);
                    }

                    Integer historyLength = configuration.historyLength();
                    int historyLengthR = historyLength < 0 ? agentInvoker.returnTaskHistoryNum() : historyLength;
                    Task taskSnapshot = this.appendTaskHistory(taskCompleted, historyLengthR);
                    return new SendMessageResponse(request.getId(), taskSnapshot);
                });
    }

    @Override
    public Mono<? extends JSONRPCResponse<?>> onSendTaskSubscribe(SendStreamingMessageRequest request, String abilityCode, String entityCode, String userId, String satoken) {
        return Mono.fromCallable(() -> {
            log.debug("onSendTaskSubscribe request: {}", request);
            MessageSendParams ps = request.getParams();
            String taskId = ps.message().getTaskId();
            String contextId = ps.message().getContextId();

            try {
                log.info("智平台收到Agent处理请求[task={} entityCode={} userId={} satoken={}]", objectMapper.writeValueAsString(request), entityCode, userId, satoken);

                // 1. check
                JSONRPCErrorResponse error = this.validRequest(request);
                if (error != null) {
                    return new SendMessageResponse(request.getId(), error.getError());
                }

                // 3. save
                this.saveTask(ps);

                // 保存历史会话（A2A格式会话请求）
                if (a2AChatRecordAble.list(entityCode, abilityCode, userId, contextId).isEmpty()) {
                    // 当前会话中首个问题
                    saveHistorySession(objectMapper.writeValueAsString(ps), contextId, abilityCode, entityCode, userId, extractUserQuery(ps), 0);
                } else {
                    // 当前会话中非首个问题
                    saveHistorySession(objectMapper.writeValueAsString(ps), contextId, abilityCode, entityCode, userId, "", 0);
                }

                this.updateStore(taskId, new TaskStatus(TaskState.WORKING), null);

                // 4. init event queue
                this.initEventQueue(taskId, false);

                // 5. subscribe agent stream data
                agentInvoker.invokeStream(request, abilityCode, entityCode, userId, satoken)
                        .filter(Objects::nonNull)
                        .subscribeOn(Schedulers.boundedElastic())
                        .subscribe(data -> {
                            try {
                                if (data.equals("FILTERED")) {
                                    // 过滤掉调用内部子智能体AIAgent时，执行结果中的部分中间步骤输出，只留思考及结果
                                    return;
                                }

                                // 子智能体状态及产物更新事件
                                if (data instanceof SendStreamingMessageResponse streamingMessageResponse) {
                                    StreamingEventKind streamingEventKind = streamingMessageResponse.getResult();
                                    if (null == streamingEventKind) {
                                        log.error("返回值报错", streamingMessageResponse.getError());
                                        return;
                                    }

                                    // 改变子智能体 状态更新的final状态
                                    if (streamingEventKind instanceof TaskStatusUpdateEvent taskStatusUpdateEvent && taskStatusUpdateEvent.isFinal()) {
                                        TaskStatusUpdateEvent newTaskStatusUpdateEvent = new TaskStatusUpdateEvent.Builder()
                                                .taskId(taskStatusUpdateEvent.getTaskId())
                                                .contextId(taskStatusUpdateEvent.getContextId())
                                                .metadata(taskStatusUpdateEvent.getMetadata())
                                                .status(new TaskStatus(TaskState.WORKING, taskStatusUpdateEvent.getStatus().message(), taskStatusUpdateEvent.getStatus().timestamp()))
                                                .isFinal(false)
                                                .build();

                                        this.enqueueEvent(taskId, newTaskStatusUpdateEvent);

                                        // 保存历史会话（A2A格式会话状态更新响应）
                                        saveHistorySession(objectMapper.writeValueAsString(newTaskStatusUpdateEvent), contextId, abilityCode, entityCode, userId, "", 0);

                                        return;
                                    }

                                    this.enqueueEvent(taskId, streamingEventKind);

                                    // 保存历史会话（A2A格式会话状态更新响应）
                                    saveHistorySession(objectMapper.writeValueAsString(streamingEventKind), contextId, abilityCode, entityCode, userId, "", 0);

                                    return;
                                }

                                StreamData streamData = (StreamData) data;
                                Artifact artifact = streamData.getArtifact();

                                this.updateStore(taskId, new TaskStatus(TaskState.WORKING), Collections.singletonList(artifact));

                                // 7. artifact event 规划智能体产物更新事件
                                if (artifact != null) {
                                    // 兼容文生图、思维导图的产物格式
                                    TaskArtifactUpdateEvent.Builder taskArtifactUpdateEventBuilder = new TaskArtifactUpdateEvent.Builder()
                                            .taskId(taskId)
                                            .contextId(contextId)
                                            .artifact(artifact)
                                            .append(false)
                                            .lastChunk(streamData.isEndStream());

                                    if (artifact.parts().get(0) instanceof FilePart) {
                                        taskArtifactUpdateEventBuilder.metadata(Map.of("isresult", true));
                                    }

                                    TaskArtifactUpdateEvent taskArtifactUpdateEvent = taskArtifactUpdateEventBuilder
                                            .build();
                                    this.enqueueEvent(taskId, taskArtifactUpdateEvent);
                                    // 保存历史会话（A2A格式会话产物响应）
                                    saveHistorySession(objectMapper.writeValueAsString(taskArtifactUpdateEvent), contextId, abilityCode, entityCode, userId, "", 0);
                                    return;
                                }

                                // 6. status event
                                TaskStatusUpdateEvent taskStatusUpdateEvent = new TaskStatusUpdateEvent.Builder()
                                        .taskId(taskId)
                                        .contextId(contextId)
                                        .status(new TaskStatus(TaskState.COMPLETED))
                                        .isFinal(true)
                                        .build();
                                this.enqueueEvent(taskId, taskStatusUpdateEvent);
                                // 保存历史会话（A2A格式会话状态完成响应）
                                saveHistorySession(objectMapper.writeValueAsString(taskStatusUpdateEvent), contextId, abilityCode, entityCode, userId, "", 0);
                            } catch (JsonProcessingException jsonProcessingException) {
                                log.error("保存历史记录时，序列化失败", jsonProcessingException);
                            }
                        });
            } catch (Exception e) {
                log.error("Error in SSE stream, requestId: {}, error: {}", request.getId(), e.getMessage(), e);
                throw new RuntimeException(e);
//                return new JSONRPCResponse<>(request.getId(), new InternalError("An error occurred while streaming the response"));
            }
            return null;
        });
    }

    private void saveHistorySession(String history, String contextId, String abilityCode, String entityCode, String userId, String question, int supplementFlag) {
        a2AChatRecordAble.save(contextId, history, abilityCode, entityCode, userId, question, supplementFlag);
    }

    String extractUserQuery(MessageSendParams ps) {
        List<Part<?>> parts = ps.message().getParts();
        return parts.stream()
                .filter(p -> p instanceof TextPart)
                .map(p -> ((TextPart) p).getText())
                .collect(Collectors.joining("\n"));
    }
}
