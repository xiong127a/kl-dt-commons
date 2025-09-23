package com.zb.kl.kldtcommons.entity.dto;

import com.alibaba.fastjson.JSONArray;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

/**
 * @Author: wyt
 * @CreateTime: 2025-09-22  17:24
 * @Description: TODO
 */
@Getter
@Setter
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EntityAlignmentDetails {
    String entityId;
    String entityCode;
    String entityName;
    JSONArray properties;
}
