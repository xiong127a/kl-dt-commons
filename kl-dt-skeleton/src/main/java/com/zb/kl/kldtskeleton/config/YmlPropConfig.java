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
    @Value("${digitaltwin.gatewayUrl:}")
    private String gatewayUrl;

    @Value("${nebula.abilityCenterCode:}")
    private String nebulaAbilityCenterCode;

    @Value("${nebula.enabled:true}")
    private Boolean nebulaEnabled;

    @Value("${ignite.edge.executeModel:}")
    private String igniteExecuteModel;

    @Value("${ignite.edge.planExecuteTimeOut:5}")
    private Integer planExecuteTimeOut;

    @Value("${ignite.edge.knnDist:0.5}")
    private Double knnDist;

    @Value("${super.ai.datasourceId:146}")
    private String datasourceId;

    @Value("${super.ai.totalTaskTimeOut:10}")
    private Integer totalTaskTimeOut;

    @Value("${super.ai.subTaskTimeOut:3}")
    private Integer subTaskTimeOut;

    @Value("${super.ai.superAIAbilityCode:18961714392032}")
    private String superAIAbilityCode;

    @Value("${super.ai.commonAIAbilityCode:17060192942944}")
    private String commonAIAbilityCode;

    @Value("${super.ai.commonAIManagerCode:ENTITY_agemtmanage}")
    private String commonAIManagerCode;

    @Value("${super.ai.cloneMachineAbilityCode:ENTITY_agemtmanage}")
    private String cloneMachineAbilityCode;

}
