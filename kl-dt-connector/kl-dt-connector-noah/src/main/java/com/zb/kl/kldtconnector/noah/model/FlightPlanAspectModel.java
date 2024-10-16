package com.zb.kl.kldtconnector.noah.model;

import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtconnector.noah.NoahDigitalSystem;
import com.zb.kl.kldtconnector.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemAdapterRequester;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/1 9:56
 * @description: noah aspect model
 */
public class FlightPlanAspectModel extends AspectModel implements DigitalSystemAdapterRequester {

    private NoahDigitalSystem digitalSystemProvider;

    private FlightPlanAdapter<AspectModel, DigitalSystemConnParam> adapter;

    public void setDigitalSystemProvider(NoahDigitalSystem digitalSystemProvider) {
        this.digitalSystemProvider = digitalSystemProvider;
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

            if (!this.digitalSystemProvider.isSupportAdapter(clazz)) {
                return null;
            }

            if (!this.digitalSystemProvider.checkConnected()) {
                return null;
            }

            this.adapter = ((FlightPlanAdapter<AspectModel, DigitalSystemConnParam>) this.digitalSystemProvider.getAdapterInstance(clazz,
//                    getDigitalTwin().getAbilityCode(),
                    Constant.DEFAULT_ABILITY_CENTER_CODE,
                    getDigitalTwin().getId(), getDigitalTwinPropertyId(), this.getProvider()));

            return this.adapter.listFlightPlanPage(param.get("current"), param.get("size"));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
