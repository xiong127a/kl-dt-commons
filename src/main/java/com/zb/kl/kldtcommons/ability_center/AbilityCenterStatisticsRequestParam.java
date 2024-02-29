package com.zb.kl.kldtcommons.ability_center;

import lombok.Data;

import java.io.Serializable;


@Data
public class AbilityCenterStatisticsRequestParam implements Serializable {

    /**
     * 孪生体名称
     */
    private String name;

    /**
     * 发布状态: 1:已发布 2:已保存 3:未编排
     */
    private String publishState;

    /**
     * 孪生体对象id的集合，多个之间以逗号分隔
     */
    private String twinIds;

}
