package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.ISourceObject;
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
public class ServiceDefinition extends BaseObject implements ISourceObject {

    private String category;
    /**
     * 这些废弃的属性用extraInfos代替，暂不移除
     */
    @Deprecated
    private Boolean isAllowOverride;
    @Deprecated
    private Boolean open;
    @Deprecated
    private Boolean isLocalOnly;
    @Deprecated
    private Boolean isAsyncExec;
    @Deprecated
    private Boolean isPrivately;
    private FieldDefinition result = new FieldDefinition("result", "result", DataType.NOTHING.name());
    private String resultSchema;
    private List<FieldDefinition> parameters = new ArrayList<>();
    private Map<String, Object> extraInfos;

    private String sourceType;
    private String sourceCode;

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
    public String getSourceType() {
        return sourceType;
    }

    @Override
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    @Override
    public String getSourceCode() {
        return sourceCode;
    }

    @Override
    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }
}
