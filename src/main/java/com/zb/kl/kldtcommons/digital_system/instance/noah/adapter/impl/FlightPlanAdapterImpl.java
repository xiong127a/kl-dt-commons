package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl;

import com.zb.kl.kldtcommons.common.utils.HttpClient;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.test.FlightPlanAspectModel;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/26 10:18
 * @description: flight plan adapter impl
 */
public class FlightPlanAdapterImpl extends BaseAdapter implements FlightPlanAdapter<FlightPlanAspectModel, NoahDigitalSystemConnParam> {

    private static final Log logger = LogFactory.getLog(FlightPlanAdapterImpl.class);

    private static final String FLIGHT_PLAN_PAGE = "/ds-server/noah-ds-api/kldttest";

    private NoahDigitalSystemConnParam connParam;
    private NoahDigitalSystem noahDigitalSystem;

    public FlightPlanAdapterImpl() {
    }

    @Override
    public String getAspectModelName() {
        return null;
    }

    @Override
    public void init(NoahDigitalSystemConnParam connParam, String abilityId, String digitalTwinId, String propId, DigitalSystem digitalSystem) {
        this.connParam = connParam;
        this.noahDigitalSystem = (NoahDigitalSystem) digitalSystem;
    }

    @Override
    public Object listFlightPlanPage(Map<String, Object> param) {
        logger.info("enter FlightPlanAdapterImpl.listFlightPlanPage() param = " + param);
        Integer current = (Integer) param.getOrDefault("current", 1);
        Integer size = (Integer) param.getOrDefault("size", 10);
        return noahDigitalSystem.listFlightPlanPage(current, size);
    }
}
