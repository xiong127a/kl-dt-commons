package com.zb.kl.kldtmetadata.metadata;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.ExtraInfoCollection;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import lombok.Data;
import lombok.ToString;
import org.json.JSONObject;

import java.util.*;

/**
 * @author qianyue
 * @since 2019-10-23
 */
@Data
@ToString(exclude = {"extraInfoCollection"}, callSuper = true)
public class FieldDefinition extends BaseObject implements Cloneable {

    private String dataType;

    //private FieldExtraInfo extraInfo;
    private Map<String, Object> extraInfos = new TreeMap<>();

    private int order;

    private ExtraInfoCollection extraInfoCollection;

    public FieldDefinition() {
    }

    public FieldDefinition(String code, String dataType) {
        super(code);
        this.dataType = dataType;
    }

    public FieldDefinition(String code, String description, String dataType) {
        super(code, description);
        this.dataType = dataType;
    }

    public FieldDefinition(String code, String description, DataType dataType) {
        super(code, description);
        this.setDataType(dataType.name());
    }

    public FieldDefinition(String code, String name, String description, DataType dataType) {
        super(code, name, description);
        this.setDataType(dataType.name());

    }

    public FieldDefinition(String id, String code, String name, String description, DataType dataType) {
        super(id, code, name, description);
        this.setDataType(dataType.name());
    }

    public FieldDefinition(String code, String name, String description, String dataType) {
        super(code, name, description);
        this.dataType = dataType;
    }

    public FieldDefinition(String code, DataType dataType) {
        super(code, code);
        this.setDataType(dataType.name());
    }

    public static FieldDefinition fromJSON(JSONObject jsonObj) throws Exception {

        FieldDefinition field = new FieldDefinition();
        field.setCode(jsonObj.getString("code").trim());
        if (jsonObj.has("name")) {
            field.setName(jsonObj.getString("name").trim());
        }
        if (jsonObj.has("dataType")) {
            field.setDataType(jsonObj.getString("dataType"));
        }
        field.setDescription(jsonObj.optString("description", ""));
        field.setOrder(jsonObj.optInt("ordinal", 0));

        JSONObject jsonExtraInfos = jsonObj.optJSONObject("extraInfos");
        if (null != jsonExtraInfos) {

            Map<String, Object> extraInfos = new HashMap<>();
            Iterator<String> iExtraInfos = jsonExtraInfos.keys();
            while (iExtraInfos.hasNext()) {

                String extraInfo = iExtraInfos.next();
                extraInfos.put(extraInfo, jsonExtraInfos.get(extraInfo));
            }

            field.setExtraInfos(extraInfos);
        }

        return field;
    }

    @JsonIgnore
    @JSONField(serialize = false, deserialize = false)
    public boolean isRequired() {
        return getExtraInfoCollection().getBooleanExtraInfo(ExtraInfos.EXTRA_INFO_ISREQUIRED, false);
    }

    @JsonIgnore
    @JSONField(serialize = false, deserialize = false)
    public IBasicType getDefaultValue() {
        return getExtraInfoCollection().get(ExtraInfos.EXTRA_INFO_DEFAULTVALUE);
    }

    @JsonIgnore
    @JSONField(serialize = false, deserialize = false)
    public IBasicType getMaxLength() {
        return getExtraInfoCollection().get(ExtraInfos.EXTRA_INFO_MAXLENGTH);
    }

    @JsonIgnore
    @JSONField(serialize = false, deserialize = false)
    public ExtraInfoCollection getExtraInfoCollection() {
        if (null != extraInfoCollection) {
            return extraInfoCollection;
        }
        synchronized (this) {
            if (null == extraInfoCollection) {
                try {
                    extraInfoCollection = convertExtraInfoCollection(DataType.lookup(dataType), extraInfos);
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
        FieldDefinition fd = new FieldDefinition(this.getCode(), this.getDescription());
        fd.setName(this.getName());
        fd.setDataType(this.getDataType());
        fd.setOrder(this.getOrder());
        return fd;
    }

    public JSONObject toJSON() throws Exception {

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("id", getId());
        jsonObject.put("code", getCode());
        jsonObject.put("name", getName());
        jsonObject.put("description", getDescription());
        jsonObject.put("dataType", dataType);
        jsonObject.put("ordinal", order);

        if (null != extraInfos && !extraInfos.isEmpty()) {


            JSONObject jsonExtraInfos = new JSONObject();
            for (Map.Entry<String, Object> kv : extraInfos.entrySet()) {

                jsonExtraInfos.put(kv.getKey(), kv.getValue());
            }

            jsonObject.put("extraInfos", jsonExtraInfos);
        }

        return jsonObject;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FieldDefinition that = (FieldDefinition) o;
        return Objects.equals(dataType, that.dataType) && Objects.equals(getCode(), that.getCode());
    }

    @Override
    public int hashCode() {

        return Objects.hash(dataType, getCode());
    }
}

