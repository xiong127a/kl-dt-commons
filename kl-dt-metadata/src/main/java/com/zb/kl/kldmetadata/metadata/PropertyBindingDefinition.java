package com.zb.kl.kldmetadata.metadata;

import com.zb.kl.kldmetadata.types.BaseObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * .
 *
 * @author qianyue
 * @since 2024-01-09
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PropertyBindingDefinition extends BaseObject {

    private String aspectId;
    private String digitalSystemID;
    private Map<String, Object> extraInfos;
}
