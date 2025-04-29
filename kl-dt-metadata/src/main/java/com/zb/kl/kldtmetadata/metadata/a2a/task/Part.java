package com.zb.kl.kldtmetadata.metadata.a2a.task;

import com.zb.kl.kldtmetadata.metadata.a2a.enums.PartType;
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
public abstract class Part {

    private PartType type;
    private Map<String, Object> metadata;

}