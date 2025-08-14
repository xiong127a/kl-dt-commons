package com.zb.kl.kldtmetadata.model.gagteway;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Schema(title = "发送流式请求入参")
@Data
public class StreamRequestDto implements Serializable {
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

}
