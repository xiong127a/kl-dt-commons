package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.IOriginObject;
import com.zb.kl.kldtmetadata.types.OriginType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author demo2
 * @since 2019-08-14
 */
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ServiceDefinition extends BaseObject implements IOriginObject {

    private String category;
    private Boolean isAllowOverride;
    private Boolean open;
    private Boolean isLocalOnly;
    private Boolean isAsyncExec;
    private Boolean isPrivately;
    private FieldDefinition result = new FieldDefinition("result", "result", DataType.NOTHING.name());
    private String resultSchema;
    private List<FieldDefinition> parameters = new ArrayList<>();
    private Map<String, Object> extraInfos;
    private long timestamp;

    private OriginType originType;
    private String originCode;

    public FieldDefinition getParamDefinition(String paramName) {
        if (null == parameters || parameters.isEmpty() || StringUtils.isBlank(paramName)) {
            return null;
        }
        for (FieldDefinition param : parameters) {
            if (StringUtils.equals(param.getName(), paramName)) {
                return param;
            }
        }
        return null;
    }

    @Override
    public OriginType getOriginType() {
        return originType;
    }

    @Override
    public void setOriginType(OriginType originType) {
        this.originType = originType;
    }

    @Override
    public String getOriginCode() {
        return originCode;
    }

    @Override
    public void setOriginCode(String originCode) {
        this.originCode = originCode;
    }
}
