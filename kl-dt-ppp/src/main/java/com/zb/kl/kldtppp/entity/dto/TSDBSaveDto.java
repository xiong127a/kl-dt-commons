package com.zb.kl.kldtppp.entity.dto;

import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;

/**
 * @date 2024/8/26 15:57
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TSDBSaveDto<T, JT> implements Serializable {
    @Serial
    private static final long serialVersionUID = -7432243405017281824L;
    @NotBlank
    private String abilityCode;

    @NotBlank
    private String entityCode;

    @NotBlank
    private String entityPropCode;

    @NotBlank
    private String aspectAttrCode;

    @NotNull
    private IBasicType<T, JT> propertyValue;

    @NotNull
    private long millis;
}
