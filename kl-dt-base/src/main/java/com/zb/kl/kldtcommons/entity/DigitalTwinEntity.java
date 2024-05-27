package com.zb.kl.kldtcommons.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

/**
 * @date 2024/3/14 15:37
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Data
@Builder
@TableName("digital_twin_entity")
public class DigitalTwinEntity {

    /**
     * 孪生体id
     */
//    @ApiModelProperty("孪生体id")
    @TableField("digital_twin_id")
    private String digitalTwinId;

    /**
     * 孪生体实体id
     */
    @TableId("id")
    private String id;

    /**
     * 孪生体实体code
     */
    @TableField("entity_code")
    private String entityCode;
    /**
     * 孪生体实体名称
     */
    @TableField("entity_name")
    private String entityName;

    /**
     * 孪生体id
     */
    @TableField("twin_id")
    private String twinId;

    /**
     * 孪生体code
     */
    @TableField("twin_code")
    private String twinCode;

    /**
     * 孪生体名称
     */
    @TableField("twin_name")
    private String twinName;

    /**
     * 流程code
     */
    @TableField("process_code")
    private String processCode;

    /**
     * 孪生体实体显示名称
     */
//    @ApiModelProperty("孪生体实体显示名称")
    @TableField("digital_twin_entity_show_name")
    private String digitalTwinEntityShowName;

    /**
     * 数字系统孪生体实体id,实体唯一标识
     */
    @TableField("digital_system_entity_id")
    private String digitalSystemEntityId;

    /**
     * 数字系统孪生体实体id列名
     */
    @TableField("digital_system_entity_column_name")
    private String digitalSystemEntityColumnName;

    /**
     * 孪生体属性名称(数字模型在孪生体上属性名称)
     */
    @TableField("twin_prop_name")
    private String twinPropName;

    /**
     * 孪生体能力中心code
     */
    @TableField("capacity_center_code")
    private String capacityCenterCode;

    /**
     * 描述
     */
    @TableField("description")
    private String description;

    /**
     * 生成方式:1-数据驱动生成;2-用户页面添加;
     */
    @TableField("generate_type")
    private Integer generateType;

    /**
     * 孪生体能力中心id
     */
//    @ApiModelProperty("孪生体能力中心id")
    @TableField("capacity_center_id")
    private String capacityCenterId;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private String createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private String updateTime;
}