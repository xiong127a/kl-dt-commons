package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Map;

/**
 * @author demo2
 * @since 2019-08-14
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper = true)
public class ServiceImplementationDefinition extends BaseObject {

    private String processType;

    private Map<String, Object> extraInfos;

    //private String configurationtables;
//  private ConfigurationTableDocument configurationTable;

}
