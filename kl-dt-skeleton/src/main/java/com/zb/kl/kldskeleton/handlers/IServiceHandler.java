package com.zb.kl.kldskeleton.handlers;

import com.zb.kl.kldmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldskeleton.service.IServiceProvider;
import com.zb.kl.kldmetadata.types.DataSet;
import com.zb.kl.kldmetadata.types.collections.KVCollection;

/**
 *
 *  服务处理器
 *
 * @author demo2
 * @since 2019-08-15
 */
public interface IServiceHandler {
    /**
     * 初始化服务处理器
     *
     * @throws Exception
     */
    void initialize() throws Exception;

    /**
     * 执行服务
     *
     * @param serviceProvider
     * @param params
     * @return
     * @throws Exception
     */
    DataSet processService(IServiceProvider serviceProvider, KVCollection params) throws Exception;

    /**
     * 设置服务定义
     *
     * @param serviceDef
     */
    void setServiceDefinition(ServiceDefinition serviceDef);

    /**
     * 设置服务实现定义
     *
     * @param serviceImpl
     */
    void setServiceImplementation(ServiceImplementationDefinition serviceImpl);

}
