package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.BaseObject;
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
public class FieldDefinition extends BaseObject implements Cloneable {

    private String dataType;

    //private FieldExtraInfo extraInfo;
    private Map<String, Object> extraInfos = new TreeMap<>();

    private int order;

    private ExtraInfoCollection extraInfoCollection;

    public FieldDefinition() {
    }

    public FieldDefinition(String name, String dataType) {
        super(name);
        this.dataType = dataType;
    }

    public FieldDefinition(String name, String description, String dataType) {
        super(name, description);
        this.dataType = dataType;
    }

    public FieldDefinition(String name, String description, DataType dataType) {
        super(name, description);
        this.setDataType(dataType.name());
    }
    public FieldDefinition(String name, DataType dataType) {
        super(name, name);
        this.setDataType(dataType.name());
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
                    extraInfoCollection = convertExtraInfoCollection(DataType.valueOf(dataType), extraInfos);
                } catch (Exception e) {
                    throw new RuntimeException("Parser extra info failed.", e);
                }
            }
        }
        return extraInfoCollection;
    }

    private ExtraInfoCollection convertExtraInfoCollection(DataType dataType, Map<String, Object> extraInfos) throws Exception {
        ExtraInfoCollection extraInfoColl = new ExtraInfoCollection();

        if (null != extraInfos && !extraInfos.isEmpty()) {
            for (Map.Entry<String, Object> kv : extraInfos.entrySet()) {
                String extraInfoName = kv.getKey();
                if (ExtraInfos.isTypeSpecific(extraInfoName)) {
                    extraInfoColl.put(extraInfoName, DataType.convertToPrimitive(kv.getValue(), dataType));
                    continue;
                }
                extraInfoColl.put(extraInfoName, DataType.convertToPrimitive(kv.getValue(), ExtraInfos.getExtraInfoType(extraInfoName)));
            }
        }
        return extraInfoColl;
    }

    public FieldDefinition clone() {
        FieldDefinition fd = new FieldDefinition(this.getName(), this.getDescription());
        fd.setDataType(this.getDataType());
        fd.setOrder(this.getOrder());
        return fd;
    }

}

