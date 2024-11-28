package com.zb.kl.kldtcommons.entity.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2024-11-27  18:38
 * @Description: TODO
 */
@Getter
@Setter
public class EntityAlias {
    private String entityId;
    private String entityCode;
    private String entityName;
    private List<Alias> alias;
}
