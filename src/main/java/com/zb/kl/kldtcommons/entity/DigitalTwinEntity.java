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
//@ApiModel(value = "孪生体实体", description = "孪生体实体")
public class DigitalTwinEntity {

    /**
     * 主键id
     */
//    @ApiModelProperty("主键id")
    @TableId("id")
    private String id;

    /**
     * 孪生体id
     */
//    @ApiModelProperty("孪生体id")
    @TableField("digital_twin_id")
    private String digitalTwinId;

    /**
     * 流程id
     */
//    @ApiModelProperty("流程id")
    @TableField("process_code")
    private String processCode;


    /**
     * 孪生体名称
     */
//    @ApiModelProperty("孪生体名称")
    @TableField("digital_twin_name")
    private String digitalTwinName;


    /**
     * 孪生体实体id
     */
//    @ApiModelProperty("孪生体实体id")
    @TableField("digital_twin_entity_id")
    private String digitalTwinEntityId;


    /**
     * 孪生体实体名称
     */
//    @ApiModelProperty("孪生体实体名称")
    @TableField("digital_twin_entity_name")
    private String digitalTwinEntityName;

    /**
     * 孪生体实体显示名称
     */
//    @ApiModelProperty("孪生体实体显示名称")
    @TableField("digital_twin_entity_show_name")
    private String digitalTwinEntityShowName;

    /**
     * 数字系统孪生体实体id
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
    @TableField("digital_twin_prop_name")
    private String digitalTwinPropName;

    /**
     * 孪生体能力中心id
     */
//    @ApiModelProperty("孪生体能力中心id")
    @TableField("capacity_center_id")
    private String capacityCenterId;

    /**
     * 创建时间
     */
//    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private String createTime;

    /**
     * 更新时间
     */
//    @ApiModelProperty("更新时间")
    @TableField("update_time")
    private String updateTime;
}