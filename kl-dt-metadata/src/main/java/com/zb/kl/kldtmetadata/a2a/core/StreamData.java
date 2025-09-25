package com.zb.kl.kldtmetadata.a2a.core;


import io.a2a.spec.Artifact;
import io.a2a.spec.Message;
import io.a2a.spec.TaskState;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.annotation.Nullable;

/**
 * 
 * @date 2025/4/30 23:36
 * @desc
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class StreamData {
    private TaskState state;
    @NotEmpty
    private Message message;
    @Nullable
    private Artifact artifact;
    /**
     * indicate stream whether end
     * so the endStream of last StreamData must be true
     */
    private boolean endStream;
}
