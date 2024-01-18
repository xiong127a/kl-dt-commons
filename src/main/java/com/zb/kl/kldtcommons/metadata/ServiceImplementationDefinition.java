package com.zb.kl.kldtcommons.metadata;

import lombok.Data;
import lombok.ToString;

import java.util.Map;

/**
 * @author demo2
 * @since 2019-08-14
 */
@Data
@ToString(callSuper = true)
public class ServiceImplementationDefinition {

    private String name;

    private String description;

    private String processType;

    private Map<String, Object> extraInfo;

    //private String configurationtables;
//  private ConfigurationTableDocument configurationTable;

}
