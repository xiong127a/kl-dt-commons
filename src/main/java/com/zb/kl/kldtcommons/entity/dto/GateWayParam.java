package com.zb.kl.kldtcommons.entity.dto;

import lombok.Data;

/**
 * @date 2024/5/8 16:46
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Data
public class GateWayParam {
    //能力中心id/项目code
    private Long abilityId;

    //数字线程code
    private Long processCode;

    //孪生体id
    private String twinId;

    //端口号,有端口时填写,如8081
    private String port;

    //方法地址(类和方法路径,如test/query,GET时参数拼在后面),如：/digitalTwin/create
    private String method;

    //调用方式,POST、GET,如:POST
    private String requestType;
}
