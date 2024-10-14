package com.zb.kl.kldtcommons.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtmetadata.types.LinkType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 关系（孪生体）对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
@Data
@TableName("model_relation")
@ApiModel(value = "关系（孪生体）对象", description = "关系（孪生体）对象")
public class ModelRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 模型（孪生体、数字模型等）关系主键id
    */
    
    @ApiModelProperty("模型（孪生体、数字模型等）关系主键id")
    @TableId("id")
    private String id;

    /**
     * 关系名称
    */
    
    @ApiModelProperty("关系名称")
    @TableField("name")
    private String name;

    /**
     * 关系唯一编码code
    */
    
    @ApiModelProperty("关系唯一编码code")
    @TableField("code")
    private String code;

    /**
     * 备注
    */
    
    @ApiModelProperty("备注")
    @TableField("description")
    private String description;

    /**
     * 当前模型（孪生体、数字模型等）id，关联表id（model_information表的id）
    */
    
    @ApiModelProperty("当前模型（孪生体、数字模型等）id，关联表id（model_information表的id）")
    @TableField("model_id")
    private String modelId;

    /**
     * 当前模型（孪生体、数字模型等）名称
    */
    
    @ApiModelProperty("当前模型（孪生体、数字模型等）名称")
    @TableField("model_name")
    private String modelName;

    /**
     * 当前模型（孪生体、数字模型等）唯一编码code
    */
    
    @ApiModelProperty("当前模型（孪生体、数字模型等）唯一编码code")
    @TableField("model_code")
    private String modelCode;

    /**
     * 关联孪生体的id，外键关联id（model_information表的id）
    */
    
    @ApiModelProperty("关联孪生体的id，外键关联id（model_information表的id）")
    @TableField("relation_id")
    private String relationId;

    /**
     * 关联孪生体code
    */
    
    @ApiModelProperty("关联孪生体code")
    @TableField("relation_code")
    private String relationCode;

    /**
     * 关联孪生体名称
    */
    
    @ApiModelProperty("关联孪生体名称")
    @TableField("relation_name")
    private String relationName;

    /**
     * 关系类型（继承、关联、组合、聚合）
    */
    
    @ApiModelProperty("关系类型（继承、关联、组合、聚合）")
    @TableField("relation_type")
    private String relationType;

    /**
     * 连接类型（1-1、1-M、M-1、M-M）
    */
    
    @ApiModelProperty("连接类型（1-1、1-M、M-1、M-M）")
    @TableField("link_type")
    private LinkType linkType;

    /**
     * 可见性
    */
    
    @ApiModelProperty("可见性")
    @TableField("visible")
    private Boolean visible;

    /**
     * 可见性
     */

    @ApiModelProperty("来源类型（Unknown：未知, Builtin：内置, UserDef：自定义, Extension：扩展或继承）")
    @TableField("source_type")
    private String sourceType;

    /**
     * 可见性
     */

    @ApiModelProperty("来源模型code（关联model_information表code），可能会有内置模型code")
    @TableField("source_code")
    private String sourceCode;

    /**
     * 是否删除（0:否、1:是）
    */
    
    @ApiModelProperty("是否删除（0:否、1:是）")
    @TableField("deleted")
    private Boolean deleted;

    /**
     * 创建者的id
    */
    
    @ApiModelProperty("创建者的id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者的id
    */
    
    @ApiModelProperty("更新者的id")
    @TableField("updater_id")
    private String updaterId;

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


}