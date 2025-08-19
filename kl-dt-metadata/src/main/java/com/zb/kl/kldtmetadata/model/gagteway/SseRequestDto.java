package com.zb.kl.kldtmetadata.model.gagteway;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Schema(title = "建立SSE长连接入参")
@Data
public class SseRequestDto implements Serializable {
    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "sessionId,非必传,传时会根据此sessionId建立连接")
    private String sessionId;

}
