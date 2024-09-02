package com.zb.kl.kldtcommons.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 孪生体编排关系表对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:27
 */
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("arrange_digital_twin_relation")
@ApiModel(value = "孪生体编排关系表对象", description = "孪生体编排关系表对象")
public class ArrangeDigitalTwinRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 孪生体关系主键id
    */
    
    @ApiModelProperty("孪生体关系主键id")
    @TableId("id")
    private String id;

    @ApiModelProperty("code")
    private String code;

    /**
     * 关系名称
    */
    
    @ApiModelProperty("关系名称")
    @TableField("name")
    private String name;

    /**
     * 所属孪生体,本身的树节点id(arrange_digital_twin_manage_menu表的twin_id)
    */
    
    @ApiModelProperty("所属孪生体,本身的树节点id(arrange_digital_twin_manage_menu表的twin_id)")
    @TableField("twin_id")
    private String twinId;

    /**
     * 所属孪生体,本身的树节点show_name(digital_twin_manage_menu表的名称)
     */
    @ApiModelProperty("所属孪生体,本身的树节点show_name(digital_twin_manage_menu表的name)")
    @TableField(exist = false)
    private String twinName;

    /**
     * 所属孪生体，外键关联的树节点id(arrange_digital_twin_manage_menu表的twin_id)
    */
    @ApiModelProperty("所属孪生体，外键关联的树节点id(arrange_digital_twin_manage_menu表的twin_id)")
    @TableField("twin_relation_id")
    private String twinRelationId;

    /**
     * 所属孪生体，外键关联的树节点show_name(arrange_digital_twin_manage_menu表的show_name)
     */
    @ApiModelProperty("所属孪生体，外键关联的树节点show_name(arrange_digital_twin_manage_menu表的show_name)")
    @TableField(exist = false)
    private String twinRelationName;

    /**
     * 创建时间
    */
    
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    
    @ApiModelProperty("修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
    */
    
    @ApiModelProperty("创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    
    @ApiModelProperty("更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 备注
    */
    
    @ApiModelProperty("备注")
    @TableField("description")
    private String description;

    /**
     * 能力中心id
     */
    @ApiModelProperty("能力中心id")
    @TableField("ability_id")
    private String abilityId;

    /**
     * 编排后孪生体id
     */
    @ApiModelProperty("编排后孪生体id(arrange_digital_twin_manage_menu)")
    @TableField("arrange_twin_id")
    private String arrangeTwinId;


}