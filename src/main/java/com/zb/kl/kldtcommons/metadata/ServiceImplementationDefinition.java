package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.BaseObject;
import lombok.Data;
import lombok.ToString;

import java.util.Map;

/**
 * @author demo2
 * @since 2019-08-14
 */
@Data
@ToString(callSuper = true)
public class ServiceImplementationDefinition extends BaseObject {

    private String processType;

    private Map<String, Object> extraInfos;

    //private String configurationtables;
//  private ConfigurationTableDocument configurationTable;

}
