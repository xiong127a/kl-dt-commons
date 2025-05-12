package com.zb.kl.kldtppp.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.InputStream;
import java.io.Serializable;

/**
 * @date 2024/8/26 14:52
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ObjectStorageSaveDto implements Serializable {
    @NotBlank
    private String abilityCode;

    @NotBlank
    private String entityCode;

    @NotBlank
    private String entityPropCode;

    @NotBlank
    private String aspectAttrCode;

    @NotNull
    private InputStream aspectPropStream;

    @NotBlank
    private String contentType;

    @NotEmpty
    private long millis;
}
