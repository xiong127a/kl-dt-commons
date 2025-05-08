package com.zb.kl.kldtmetadata.a2a.domain.error;

import com.zb.kl.kldtmetadata.a2a.domain.Nullable;
import lombok.Data;

/**
 * 
 */
@Data
public class JsonRpcError {
    private int code;
    private String message;
    @Nullable
    private Object data;
}
