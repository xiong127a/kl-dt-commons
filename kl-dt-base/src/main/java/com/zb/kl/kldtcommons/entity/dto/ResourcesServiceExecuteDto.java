package com.zb.kl.kldtcommons.entity.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 资源服务执行入参
 */
@Data
public class ResourcesServiceExecuteDto implements Serializable {

    //端口号,有时填写，如:8081
    private String resourceCode;

    //方法地址(类和方法路径,如test/query,GET时参数拼在后面)，如：/digitalTwin/create
    private String serviceCode;

    //POST时的入参,json字符串,{"flowId":1,"twinId":"DigitalTwin-2"}
    private transient Map<String, Object> engineParams;

}

