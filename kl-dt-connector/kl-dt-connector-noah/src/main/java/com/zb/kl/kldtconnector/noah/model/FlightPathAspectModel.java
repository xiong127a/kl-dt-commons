package com.zb.kl.kldtconnector.noah.model;

import com.zb.kl.kldtconnector.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLPropertyDefinitions;
import com.zb.kl.kldtskeleton.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemAdapterRequester;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;


/**
 * @author: guo hao
 * @date: 2024/3/1 17:43
 * @description:
 */

@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "flightId", name = "flightId", description = "flightId", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "longitude", name = "longitude", description = "longitude", dataType = "DOUBLE", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "latitude", name = "latitude", description = "latitude", dataType = "DOUBLE", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "height", name = "height", description = "height", dataType = "DOUBLE", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLAspectModel(code = "FlightPathAspectModel")
@EqualsAndHashCode(callSuper = true)
@Slf4j
public class FlightPathAspectModel extends AspectModel implements DigitalSystemAdapterRequester {
    @Getter
    private FlightPathAdapter adapter;

    @Getter
    protected AbstractDigitalSystemAdapterProvider provider;

    public void setProvider(AbstractDigitalSystemAdapterProvider provider) {
        this.provider = provider;

        init();
    }

    @Override
    public Class<? extends DigitalSystemAdapter> getNeedAdapterClazz() {
        return FlightPathAdapter.class;
    }

    /**
     * 可执行对象服务内容
     */
    public void init() {
        try {
            Class<? extends DigitalSystemAdapter> clazz = this.getNeedAdapterClazz();

            this.adapter = ((FlightPathAdapter) this.provider.getAdapterInstance(clazz,
//                    getDigitalTwin().getAbilityCode(),
                    "",
                    getDigitalTwin().getId(), this.getDigitalTwinPropertyId(), this.getProvider()));

            this.adapter.setAspectModel(this);
            this.adapter.processFlightPath();
        } catch (Exception e) {
            log.error("FlightPathAspectModel init error !");
        }
    }

}
