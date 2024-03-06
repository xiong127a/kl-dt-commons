package com.zb.kl.kldtcommons.digital_system.instance.noah.test;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapterRequester;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/3/1 17:43
 * @description:
 */
@Slf4j
public class FlightPathAspectModel extends AspectModel implements DigitalSystemAdapterRequester {

    private NoahDigitalSystem provider;

    private FlightPathAdapter adapter;

    public void setProvider(NoahDigitalSystem provider) {
        this.provider = provider;
    }

    @Override
    public Class<? extends DigitalSystemAdapter> getNeedAdapterClazz() {
        return FlightPathAdapter.class;
    }

    /**
     * 可执行对象服务内容
     * @param mapping
     * @param groupId
     */
    public void test(Map<String, String> mapping, String groupId) {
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

            this.adapter.processFlightPath(mapping, groupId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
