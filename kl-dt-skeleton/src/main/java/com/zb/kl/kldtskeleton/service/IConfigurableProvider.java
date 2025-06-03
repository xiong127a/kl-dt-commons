package com.zb.kl.kldtskeleton.service;

import com.zb.kl.kldtmetadata.model.ConfigurationTableDataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicArray;

/**
 * @date 2025/4/28 17:40
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IConfigurableProvider {
    /**
     * 获取配置数据
     * @return
     */
    BasicArray<ConfigurationTableDataSet> getConfigurationData() throws Exception;
    /**
     * 设置配置数据
     * @param configs
     */
    void setConfigurationData(String configs);
}
