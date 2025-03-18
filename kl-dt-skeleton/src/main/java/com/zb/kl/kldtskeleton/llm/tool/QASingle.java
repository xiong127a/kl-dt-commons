package com.zb.kl.kldtskeleton.llm.tool;

import com.zb.kl.kldtskeleton.llm.Message;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-18  10:32
 * @Description: 单次问答集合
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QASingle {
    List<Message> messages = new ArrayList<>();
}
