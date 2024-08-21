package com.zb.kl.kldtcommons.ability_center;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


@NoArgsConstructor
@AllArgsConstructor
@Builder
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

    /**
     * 编排的id的集合
     */
    private List<String> arrangeTwinIds;

}
