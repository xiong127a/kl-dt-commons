package com.zb.kl.kldtmetadata.a2a.core;

import io.a2a.server.tasks.TaskStore;
import io.a2a.spec.*;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;
import java.util.Objects;
import java.util.UUID;

/**
 *
 * @date 2025/4/30 22:53
 * @desc
 */
@Slf4j
public class InMemoryTaskManager extends AbstractTaskManager {
    public InMemoryTaskManager(TaskStore taskStore, AgentInvoker agentInvoker) {
        super(taskStore, agentInvoker);
    }

    @Override
    public Mono<SendMessageResponse> onSendTask(SendMessageRequest request, String abilityCode, String entityCode, String userId) {
        log.info("onSendTask request: {}", request);
        MessageSendParams params = request.getParams();
        // 1. check
        JSONRPCErrorResponse error = this.validRequest(request);
        if (error != null) {
            return Mono.just(new SendMessageResponse(request.getId(), error.getError()));
        }

        String taskId = params.message().getTaskId();
        // 3. save
        this.saveTask(params);
        this.updateStore(taskId, new TaskStatus(TaskState.WORKING), null);

        // 4. agent invoke
        return agentInvoker.invoke(request, abilityCode, entityCode, userId)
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
    public Mono<? extends JSONRPCResponse<?>> onSendTaskSubscribe(SendStreamingMessageRequest request, String abilityCode, String entityCode, String userId) {
        return Mono.fromCallable(() -> {
            log.debug("onSendTaskSubscribe request: {}", request);
            MessageSendParams ps = request.getParams();
            String taskId = request.getParams().message().getTaskId();

            try {
                // 1. check
                JSONRPCErrorResponse error = this.validRequest(request);
                if (error != null) {
                    return new SendMessageResponse(request.getId(), error.getError());
                }

                // 3. save
                this.saveTask(ps);

                this.updateStore(taskId, new TaskStatus(TaskState.WORKING), null);

                // 4. init event queue
                this.initEventQueue(taskId, false);

                // 5. subscribe agent stream data
                agentInvoker.invokeStream(request, abilityCode, entityCode, userId)
                        .filter(Objects::nonNull)
                        .subscribeOn(Schedulers.boundedElastic())
                        .subscribe(data -> {
                            if (data instanceof SendStreamingMessageResponse streamingMessageResponse) {
                                StreamingEventKind streamingEventKind = streamingMessageResponse.getResult();
                                if (null == streamingEventKind) {
                                    log.error("返回值报错", streamingMessageResponse.getError());
                                    return;
                                }

                                this.enqueueEvent(taskId, streamingEventKind);
                                return;
                            }

                            StreamData streamData = (StreamData) data;
                            Message message = streamData.getMessage();
                            Artifact artifact = streamData.getArtifact();
                            TaskStatus taskStatus = new TaskStatus(streamData.getState(), message, null);

                            this.updateStore(taskId, taskStatus, Collections.singletonList(artifact));

                            // 7. artifact event
                            if (artifact != null) {
                                TaskArtifactUpdateEvent taskArtifactUpdateEvent = new TaskArtifactUpdateEvent.Builder()
                                        .taskId(taskId)
                                        .contextId(UUID.randomUUID().toString())
                                        .artifact(artifact)
                                        .build();
                                this.enqueueEvent(taskId, taskArtifactUpdateEvent);
                            }

                            // 6. status event
                            TaskStatusUpdateEvent taskStatusUpdateEvent = new TaskStatusUpdateEvent.Builder()
                                    .taskId(taskId)
                                    .status(taskStatus)
                                    .isFinal(streamData.isEndStream())
                                    .contextId(message == null ? UUID.randomUUID().toString() : message.getContextId())
                                    .build();
                            this.enqueueEvent(taskId, taskStatusUpdateEvent);
                        });
            } catch (Exception e) {
                log.error("Error in SSE stream, requestId: {}, error: {}", request.getId(), e.getMessage(), e);
                throw new RuntimeException(e);
//                return new JSONRPCResponse<>(request.getId(), new InternalError("An error occurred while streaming the response"));
            }
            return null;
        });
    }
}
