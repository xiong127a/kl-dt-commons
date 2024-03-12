package com.zb.kl.kldtcommons.digital_system.instance.noah.test;

import com.zb.kl.kldtcommons.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapterRequester;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/3/1 17:43
 * @description:
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class FlightPathAspectModel extends AspectModel implements DigitalSystemAdapterRequester {
    private String flightId;

    private Double longitude;

    private Double latitude;

    private Double height;

//    private NoahDigitalSystem provider;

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

            if (!this.provider.isSupportAdapter(clazz)) {
                log.error("The digital-system does not support this adapter {}", clazz);
                return;
            }

            if (!this.provider.checkConnected()) {
                log.error("The digital-system is not connected!");
                return;
            }

            this.adapter = ((FlightPathAdapter) this.provider.getAdapterInstance(clazz));

            this.adapter.setAspectModel(this);
            this.adapter.processFlightPath();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
