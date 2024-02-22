package com.zb.kl.kldtcommons.handlers;

import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.collections.KVCollection;

/**
 * @date 2024/2/21 14:49
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface JavaProcessor {
    JavaProcessor getInstance(Class<?> clazz, ServiceDefinition serviceDefinition) throws Exception;

    DataSet processService(Object serviceProvider, KVCollection params) throws Exception;
}
