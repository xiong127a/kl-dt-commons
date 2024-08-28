package com.zb.kl.kldtcommons.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * engine服务接口调用入参
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class EngineMethodInvokeParamDto implements Serializable {

    //端口号,有时填写，如:8081
    private String port;

    //方法地址(类和方法路径,如test/query,GET时参数拼在后面)，如：/digitalTwin/create
    private String method;

    //调用方式,POST、GET,如：POST
    private String requestType;

    //POST时的入参,JSON字符串,{"flowId":1,"twinId":"DigitalTwin-2"}
    private String params;

}
