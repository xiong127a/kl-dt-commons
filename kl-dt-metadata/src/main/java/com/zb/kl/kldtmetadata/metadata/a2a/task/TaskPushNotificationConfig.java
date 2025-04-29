package com.zb.kl.kldtmetadata.metadata.a2a.task;

import com.zb.kl.kldtmetadata.metadata.a2a.agent.PushNotificationConfig;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskPushNotificationConfig {

    private String id; // 任务ID
    private PushNotificationConfig pushNotificationConfig;

}