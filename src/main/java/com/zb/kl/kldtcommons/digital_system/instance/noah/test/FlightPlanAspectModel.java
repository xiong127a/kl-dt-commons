package com.zb.kl.kldtcommons.digital_system.instance.noah.test;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapterRequester;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtcommons.skeleton.AspectModel;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/1 9:56
 * @description: noah aspect model
 */
public class FlightPlanAspectModel extends AspectModel implements DigitalSystemAdapterRequester {

    private NoahDigitalSystem provider;

    private FlightPlanAdapter<AspectModel, DigitalSystemConnParam> adapter;

    public void setProvider(NoahDigitalSystem provider) {
        this.provider = provider;
    }

    @Override
    public Class<? extends DigitalSystemAdapter> getNeedAdapterClazz() {
        return FlightPlanAdapter.class;
    }

    /**
     * 可执行对象服务内容
     * @param param
     */
    public Object test(Map<String, Integer> param) {
        try {
            Class<? extends DigitalSystemAdapter> clazz = this.getNeedAdapterClazz();

            if (!this.provider.isSupportAdapter(clazz)) {
                return null;
            }

            if (!this.provider.checkConnected()) {
                return null;
            }

            this.adapter = ((FlightPlanAdapter<AspectModel, DigitalSystemConnParam>) this.provider.getAdapterInstance(clazz, getDigitalTwin().getAbilityCenterCode(), getDigitalTwin().getId(), getDigitalTwinPropertyId(), this.getProvider()));

            return this.adapter.listFlightPlanPage(param.get("current"), param.get("size"));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
