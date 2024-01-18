package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.ModelType;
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
public class ServiceDocument extends BaseDocument {

    private String category;
    private Boolean isAllowOverride;
    private Boolean open;
    private Boolean isLocalOnly;
    private Boolean isAsyncExec;
    private Boolean isPrivately;
    private FieldDocument results = new FieldDocument("result", "result", DataType.NOTHING.name());
    private String resultSchema;
    private List<FieldDocument> parameters = new ArrayList<>();
    private Map<String, Object> extraInfo;

    @Override
    public ModelType getModelType() {
        return ModelType.Unknown;
    }

    public FieldDocument getParamDocument(String paramName) {
        if (null == parameters || parameters.isEmpty() || StringUtils.isBlank(paramName)) {
            return null;
        }
        for (FieldDocument param : parameters) {
            if (StringUtils.equals(param.getName(), paramName)) {
                return param;
            }
        }
        return null;
    }
}
