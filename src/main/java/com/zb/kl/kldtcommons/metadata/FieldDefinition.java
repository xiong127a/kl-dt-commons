package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.ExtraInfoCollection;
import com.zb.kl.kldtcommons.types.constants.ExtraInfos;
import lombok.Data;

import java.util.Map;
import java.util.TreeMap;

/**
 * @author qianyue
 * @since 2019-10-23
 */
@Data
public class FieldDefinition implements Cloneable {

    private String name;

    private String description;

    private String dataType;

    //private FieldExtraInfo extraInfo;
    private Map<String, Object> extraInfo = new TreeMap<>();

    private int order;

    private ExtraInfoCollection extraInfoCollection;

    public FieldDefinition() {
    }

    public FieldDefinition(String name, String dataType) {
        this.name = name;
        this.dataType = dataType;
    }

    public FieldDefinition(String name, String description, String dataType) {
        this.name = name;
        this.description = description;
        this.dataType = dataType;
    }

    public IBasicType getDefaultValue() {
        return getExtraInfoCollection().get(ExtraInfos.EXTRA_INFO_DEFAULTVALUE);
    }

    public ExtraInfoCollection getExtraInfoCollection() {
        if (null != extraInfoCollection) {
            return extraInfoCollection;
        }
        synchronized (this) {
            if (null == extraInfoCollection) {
                try {
                    extraInfoCollection = convertExtraInfoCollection(DataType.valueOf(dataType), extraInfo);
                } catch (Exception e) {
                    throw new RuntimeException("Parser extra info failed.", e);
                }
            }
        }
        return extraInfoCollection;
    }

    private ExtraInfoCollection convertExtraInfoCollection(DataType dataType, Map<String, Object> extraInfo) throws Exception {
        ExtraInfoCollection extraInfos = new ExtraInfoCollection();

        if (null != extraInfo && !extraInfo.isEmpty()) {
            for (Map.Entry<String, Object> kv : extraInfo.entrySet()) {
                String extraInfoName = kv.getKey();
                if (ExtraInfos.isTypeSpecific(extraInfoName)) {
                    extraInfos.put(extraInfoName, DataType.convertToPrimitive(kv.getValue(), dataType));
                    continue;
                }
                extraInfos.put(extraInfoName, DataType.convertToPrimitive(kv.getValue(), ExtraInfos.getExtraInfoType(extraInfoName)));
            }
        }
        return extraInfos;
    }

    public FieldDefinition clone() {
        FieldDefinition fd = new FieldDefinition(this.getName(), this.getDescription());
        fd.setDataType(this.getDataType());
        fd.setOrder(this.getOrder());
        return fd;
    }

}

