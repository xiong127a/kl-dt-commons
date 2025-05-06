package com.zb.kl.kldtmetadata.metadata.a2a.task;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Artifact {

    private String name;
    private String description;
    private List<Part> parts;
    private Map<String, Object> metadata;

}