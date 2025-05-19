package com.zb.kl.kldtppp.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

/**
 * 大模型会话保存入参
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TSDBLlmSaveDto implements Serializable {
    @Serial
    private static final long serialVersionUID = -7432243405017281824L;

    /**
     * 会话id
     */
    @NotBlank
    private String sessionId;

    /**
     * 会话内容
     * [{\"role\":\"system\",\"content\":\"你是一个医生\"},{\"role\":\"user\",\"content\":\"感冒发烧吃什么药副作用小\"},{\"role\":\"assistant\",\"content\":\"连花清瘟\",\"tool_calls\":null}]
     */
    @NotBlank
    private String content;

    @NotBlank
    private String abilityCode;

}
