package com.zb.kl.kldtmetadata.a2a.core;

import com.zb.kl.kldtmetadata.a2a.domain.entity.UpdateEvent;
import com.zb.kl.kldtmetadata.a2a.domain.message.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 
 */
public interface TaskManager {
    Mono<GetTaskResponse> onGetTask(GetTaskRequest request);
    Mono<SendTaskResponse> onSendTask(SendTaskRequest request);

    Mono<CancelTaskResponse> onCancelTask(CancelTaskRequest request);

    Flux<StreamData> onSendTaskSubscribe(SendTaskStreamingRequest request);

    Mono<? extends JsonRpcResponse<?>> onResubscribeTask(TaskResubscriptionRequest request);

    Mono<GetTaskPushNotificationResponse> onGetTaskPushNotification(GetTaskPushNotificationRequest request);

    Mono<SetTaskPushNotificationResponse> onSetTaskPushNotification(SetTaskPushNotificationRequest request);

    Flux<UpdateEvent> dequeueEvent(String taskId);

    Mono<Void> closeGracefully();
}
