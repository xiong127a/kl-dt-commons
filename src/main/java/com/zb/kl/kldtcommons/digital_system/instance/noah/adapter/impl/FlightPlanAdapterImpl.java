package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl;

import com.zb.kl.kldtcommons.common.utils.HttpClient;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPlanAdapter;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/26 10:18
 * @description: flight plan adapter impl
 */
public class FlightPlanAdapterImpl extends NoahBaseService implements FlightPlanAdapter {

    private static final Log logger = LogFactory.getLog(FlightPlanAdapterImpl.class);

    private static final String FLIGHT_PLAN_PAGE = "/ds-server/noah-ds-api/kldttest";

    private NoahDigitalSystemConnParam connParam;

    public FlightPlanAdapterImpl(NoahDigitalSystemConnParam connParam) {
        this.connParam = connParam;
    }

    @Override
    public String getAspectModelName() {
        return null;
    }

    @Override
    public Object listFlightPlanPage(Map<String, Object> param) {
        logger.info("enter FlightPlanAdapterImpl.listFlightPlanPage() param = " + param);

        HttpClient httpclient = this.initHttpClient(connParam);

        String url = connParam.getCustomParams().getAddress() + FLIGHT_PLAN_PAGE;
        return httpclient.postJSON(url, param);
    }
}
