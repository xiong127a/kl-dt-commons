package com.zb.kl.kldtmetadata.a2a.core;

import io.a2a.spec.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 
 */
public interface TaskManager {
    Mono<GetTaskResponse> onGetTask(GetTaskRequest request);
    Mono<SendMessageResponse> onSendTask(SendMessageRequest request, String abilityCode, String entityCode, String userId, String satoken);

    Mono<CancelTaskResponse> onCancelTask(CancelTaskRequest request,String abilityCode, String entityCode, String userId);

    Mono<? extends JSONRPCResponse<?>> onSendTaskSubscribe(SendStreamingMessageRequest request, String abilityCode, String entityCode, String userId, String satoken);

    Flux<StreamingEventKind> dequeueEvent(String taskId);

    Mono<Void> closeGracefully();
}
