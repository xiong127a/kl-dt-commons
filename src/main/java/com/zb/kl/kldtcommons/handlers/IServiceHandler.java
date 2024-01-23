package com.zb.kl.kldtcommons.handlers;

import com.zb.kl.kldtcommons.entities.interfaces.IServiceProvider;
import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
import com.zb.kl.kldtcommons.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.collections.KVCollection;

/**
 * @author qianyue
 * @since 2024-01-19
 */
public interface IServiceHandler {

    void initialize() throws Exception;

    DataSet processService(IServiceProvider serviceProvider, KVCollection params) throws Exception;

    void setServiceDefinition(ServiceDefinition serviceDef);

    void setServiceImplementation(ServiceImplementationDefinition serviceImpl);

}
