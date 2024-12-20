package com.zb.kl.kldtskeleton.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @date 2024/10/23 17:53
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Data
@Configuration
public class YmlPropConfig {
    @Value("${dolphin.ip:}")
    private String dolphinIp;

    @Value("${nebula.abilityCenterCode:}")
    private String nebulaAbilityCenterCode;

    @Value("${nebula.enabled:false}")
    private Boolean nebulaEnabled;
}
