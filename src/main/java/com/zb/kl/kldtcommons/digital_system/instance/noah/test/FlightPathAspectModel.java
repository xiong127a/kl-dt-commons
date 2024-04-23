package com.zb.kl.kldtcommons.digital_system.instance.noah.test;

import com.zb.kl.kldtcommons.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapterRequester;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtcommons.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtcommons.metadata.annotations.KLPropertyDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLPropertyDefinitions;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;


/**
 * @author: guo hao
 * @date: 2024/3/1 17:43
 * @description:
 */

@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(name = "flightId", description = "flightId", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "longitude", description = "longitude", dataType = "DOUBLE", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "latitude", description = "latitude", dataType = "DOUBLE", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(name = "height", description = "height", dataType = "DOUBLE", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLAspectModel(name = "FlightPathAspectModel")
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class FlightPathAspectModel extends AspectModel implements DigitalSystemAdapterRequester {
    private FlightPathAdapter adapter;

    @Override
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

            //todo 暂时注释
            /*if (!this.provider.isSupportAdapter(clazz)) {
                log.error("The digital-system does not support this adapter {}", clazz);
                return;
            }

            if (!this.provider.checkConnected()) {
                log.error("The digital-system is not connected!");
                return;
            }*/

            this.adapter = ((FlightPathAdapter) this.provider.getAdapterInstance(clazz, getDigitalTwin().getCenter(), getDigitalTwin().getId(), this.getDigitalTwinPropertyId(), this.getProvider()));

            this.adapter.setAspectModel(this);
            this.adapter.processFlightPath();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
