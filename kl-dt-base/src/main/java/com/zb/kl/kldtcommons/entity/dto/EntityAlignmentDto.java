package com.zb.kl.kldtcommons.entity.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-09-22  16:52
 * @Description: TODO
 */
@Getter
@Setter
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EntityAlignmentDto {
    String id;
    String entityId;
    String entityCode;
    String entityName;
    List<String> entityBlend;
    int blendSize;
    int status;
}
