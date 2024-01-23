package com.zb.kl.kldtcommons.entities.interfaces;

import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.IBaseObject;
import com.zb.kl.kldtcommons.types.collections.KVCollection;

public interface IServiceProvider extends IBaseObject {
    DataSet executeService(String serviceName, KVCollection params) throws Exception;

    ServiceDefinition getServiceDefinition(String name);
//  ServiceDefinition getFamilyServiceDefinition(String serviceName);
//  ServiceDefinitionCollection getFamilyServiceDefinitions();
}
