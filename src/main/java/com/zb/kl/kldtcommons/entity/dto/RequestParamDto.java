package com.zb.kl.kldtcommons.entity.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 网关请求入参
 */
@Data
public class RequestParamDto implements Serializable {
    //网关参数
    private GateWayParam gateWayParam;

    //POST时的入参,JSON字符串,如：{"processCode":1,"twinId":"DigitalTwin-2"}
    private Map<String, Object> engineParams;

}

