package com.zb.kl.kldtskeleton.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @date 2024/8/28 9:30
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Data
@Configuration
public class NebulaUrlConfig {
    @Value("${nebula.url.createAbilityCenter:}")
    private String createAbilityCenterUrl;

    @Value("${nebula.url.deleteAbilityCenter:}")
    private String deleteAbilityCenterUrl;

    @Value("${nebula.url.createTwinEntity:}")
    private String createTwinEntityUrl;

    @Value("${nebula.url.deleteTwinEntity:}")
    private String deleteTwinEntityUrl;

    @Value("${nebula.url.insertTwinEntityData:}")
    private String insertTwinEntityDataUrl;

    @Value("${nebula.url.createTwinEntityRela:}")
    private String createTwinEntityRelaUrl;

    @Value("${nebula.url.insertTwinEntityRelaData:}")
    private String insertTwinEntityRelaDataUrl;

    @Value("${nebula.url.deleteTwinEntityRelaData:}")
    private String deleteTwinEntityRelaDataUrl;

    @Value("${nebula.url.getRelaEntityCode:}")
    private String relaEntityCode;

    @Value("${nebula.url.getRelaEntities:}")
    private String relaEntities;
}
