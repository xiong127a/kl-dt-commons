package com.zb.kl.kldtmetadata.metadata.a2a.task;


import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskQueryParams extends TaskIdParams {

    private int historyLength; // 返回信息中需要携带的历史信息数量

}