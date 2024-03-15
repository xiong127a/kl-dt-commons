package com.zb.kl.kldtcommons.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @date 2024/3/14 15:37
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DigitalTwinEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String digitalTwinId;

    private String digitalTwinName;

    private String digitalTwinEntityId;

    private String digitalTwinEntityName;

    private String digitalTwinEntityShowName;

    private String capacityCenterId;

    private Date createTime;

    private Date updateTime;
}
