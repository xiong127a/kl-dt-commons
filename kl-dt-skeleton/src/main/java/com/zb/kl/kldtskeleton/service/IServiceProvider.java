package com.zb.kl.kldtskeleton.service;


import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;

public interface IServiceProvider {

    String getCode();

    DataSet executeService(String serviceCode, KVCollection params) throws Exception;

    ServiceDefinition getServiceDefinition(String name);
}
