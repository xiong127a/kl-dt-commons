package com.zb.kl.kldtskeleton.digital_system.resolver;


import com.zb.kl.kldtmetadata.metadata.DigitalSystemData;

import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/2 11:52
 * @description: resolver
 */
@Deprecated
public interface Resolver {

    /**
     * resolver
     * @param basePackage
     * @return
     */
    Map<String, DigitalSystemData> resolver(String basePackage);

}
