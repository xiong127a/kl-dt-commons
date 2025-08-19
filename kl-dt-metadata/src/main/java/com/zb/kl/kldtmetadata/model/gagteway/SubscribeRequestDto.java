package com.zb.kl.kldtmetadata.model.gagteway;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Schema(title = "订阅管理入参")
@Data
public class SubscribeRequestDto implements Serializable {
    @Schema(description = "sessionId")
    private String sessionId;

    @Schema(description = "订阅/取消订阅标志:1-订阅;2-取消订阅")
    private String flag;

    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "能力中心code")
    private String abilityCode;

    @Schema(description = "本体编码")
    private String twinCode;

    @Schema(description = "订阅的事件code")
    private String eventCode;

}
