package com.zb.kl.kldtcommons.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 网关请求入参
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class RequestParamDto implements Serializable {

    //能力中心id/项目code，如:12771259453344
    private Long abilityCode;

    //数字线程code，如：1154440541120
    private Long processCode;

    //孪生体id,如：da1d10eadf5948fd9cabb8d0340c4210_12771259453344
    private String twinId;

    //孪生体编码
    private String twinCode;

    //孪生体名称
    private String twinName;

    //端口号,有时填写，如:8081
    private String port;

    //方法地址(类和方法路径,如test/query,GET时参数拼在后面)，如：/digitalTwin/create
    private String method;

    //调用方式,POST、GET,如：POST
    private String requestType;

    //POST时的入参,JSON字符串,{"flowId":1,"twinId":"DigitalTwin-2"}
    private String params;

}
