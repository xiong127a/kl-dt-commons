package com.zb.kl.kldtmetadata.model.gagteway;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Schema(title = "发送流式请求入参")
@Data
public class StreamRequestDto implements Serializable {
    @Schema(description = "sessionId")
    private String sessionId;

    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "订阅的事件code")
    private String eventCode;

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "本体编码")
    private String twinCode;

    @Schema(description = "实体编码")
    private String entityCode;

    @Schema(description = "服务编码")
    private String serviceCode;

    @Schema(description = "本次请求id,一次请求生成一个唯一的id,由前端传,必传")
    private String taskId;

    @Schema(description = "接收数据方式,1-同步;2-异步;默认为1-同步")
    private String receiveDataType;

    @Schema(description = "请求服务入参")
    private Map<String, Object> params;

}
