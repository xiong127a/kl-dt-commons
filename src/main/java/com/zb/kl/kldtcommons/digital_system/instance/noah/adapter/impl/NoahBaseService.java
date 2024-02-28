package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl;

import com.zb.kl.kldtcommons.common.utils.HttpClient;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystemConnParam;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/27 15:43
 * @description: noah base service
 */
public class NoahBaseService {

    private static final String SYSTEM_KEY = "System-key";

    /**
     * init http client
     * @return
     */
    public HttpClient initHttpClient(NoahDigitalSystemConnParam connParam) {
        Map<String, String> header = new HashMap<>();
        header.put(SYSTEM_KEY, connParam.getCustomParams().getSystemKey());
        return new HttpClient(header);
    }

}
