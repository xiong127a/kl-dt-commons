package com.zb.kl.kldtmetadata.metadata.a2a.task;

import com.zb.kl.kldtmetadata.metadata.a2a.enums.TaskState;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskStatus {

    private TaskState state;
    private String message;
    private String timestamp;

}