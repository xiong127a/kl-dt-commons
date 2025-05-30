package com.zb.kl.kldtskeleton.service;

import com.zb.kl.kldtmetadata.metadata.ConfigurationTableDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;

import java.util.List;

/**
 * @date 2025/4/28 17:40
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IConfigurableProvider {
    default DataSet getConfigurationData() { return null; }

    default void setConfigurationData(String entityId, String entityCode, DataSet configs) {}

    default List<ConfigurationTableDefinition> getConfigurationTableDefinitions() { return null; }

    default void setConfigurationTableDefinitions(final List<ConfigurationTableDefinition> confDefinitionList) {}
}
