package com.zb.kl.kldtcommons.entity.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 执行服务时前端dto对象
 * @date 2024/5/8 17:35
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Data
public class ServiceExecuteDto implements Serializable {
    //孪生体编码,ck_0508_01
    private String twinCode;

    //孪生体名称
    private String twinName;

    //服务名称,getAspectValues
    private String serviceCode;

    //执行引擎执行服务需要参数
    private transient Map<String, Object> engineParams;

    //孪生体id,2f180a0512ab4eee8791a7255ad9977d_12771259453344
    private String twinId;

    //能力中心id,12771259453344
    private Long abilityCode;

    //孪生体实体id,g
    private String entityCode;

}
