package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.BaseObject;
import lombok.Data;

import java.util.Map;

/**
 * .
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Data
public class PropertyBindingDefinition extends BaseObject {

    private String aspectId;
    private String digitalSystemID;
    private Map<String, Object> extraInfos;
}
