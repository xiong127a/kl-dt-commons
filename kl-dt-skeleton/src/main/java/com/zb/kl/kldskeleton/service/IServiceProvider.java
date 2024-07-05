package com.zb.kl.kldskeleton.service;


import com.zb.kl.kldmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldmetadata.types.DataSet;
import com.zb.kl.kldmetadata.types.collections.KVCollection;

public interface IServiceProvider {

    String getCode();

    DataSet executeService(String serviceCode, KVCollection params) throws Exception;

    ServiceDefinition getServiceDefinition(String name);
}
