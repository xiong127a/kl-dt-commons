package com.zb.kl.kldtcommons.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @date 2024/3/14 15:37
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class DigitalTwinEntityDto {
    /**
     * 孪生体实体id
     */
    private String id;

    /**
     * 孪生体实体code
     */
    private String code;

}