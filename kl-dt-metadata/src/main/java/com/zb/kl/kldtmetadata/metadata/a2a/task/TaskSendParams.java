package com.zb.kl.kldtmetadata.metadata.a2a.task;

import com.zb.kl.kldtmetadata.metadata.a2a.agent.PushNotificationConfig;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskSendParams {
    private String id; // task id
    private String sessionld;
    private Message message;
    private PushNotificationConfig pushNotification;
    private int historyLength; // 返回信息中需要携带的历史信息数量
    private Map<String, Object> metadata;

}