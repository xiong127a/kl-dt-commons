package com.zb.kl.kldtcommons.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 孪生体关系的表对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:35:15
 */
@Data
@TableName("digital_twin_relation")
@ApiModel(value = "孪生体关系的表对象", description = "孪生体关系的表对象")
public class DigitalTwinRelation implements Serializable {
    @Serial
    private static final long serialVersionUID = -8802300191646369534L;

    /**
     * 孪生体关系主键id
    */
    
    @ApiModelProperty("孪生体关系主键id")
    @TableId("id")
    private String id;

    @ApiModelProperty("编码")
    private String code;

    /**
     * 关系名称
    */
    
    @ApiModelProperty("关系名称")
    @TableField("name")
    private String name;

    /**
     * 所属孪生体,本身的树节点id(digital_twin_manage_menu表的id)
    */
    
    @ApiModelProperty("所属孪生体,本身的树节点id(digital_twin_manage_menu表的id)")
    @TableField("twin_id")
    private String twinId;

    @TableField("twin_code")
    private String twinCode;

    @ApiModelProperty("孪生体")
    @TableField(exist = false)
    private String twinName;

    /**
     * 所属孪生体，外键关联的树节点id(digital_twin_manage_menu表的id)
    */
    
    @ApiModelProperty("所属孪生体(相关孪生体的id)，外键关联的树节点id(digital_twin_manage_menu表的id)")
    @TableField("twin_relation_id")
    private String twinRelationId;

    @TableField("twin_relation_code")
    private String twinRelationCode;

    @TableField("twin_relation_name")
    private String twinRelationName;

    @ApiModelProperty("相关孪生体")
    @TableField(exist = false)
    private String twinRelation;

    /**
     * 创建时间
    */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
    */
    @JsonIgnore
    @ApiModelProperty("创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
    */
    @JsonIgnore
    @ApiModelProperty("更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 备注
    */
    
    @ApiModelProperty("备注")
    @TableField("description")
    private String description;

}