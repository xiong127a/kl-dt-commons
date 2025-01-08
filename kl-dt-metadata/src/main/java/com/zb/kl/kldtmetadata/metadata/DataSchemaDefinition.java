package com.zb.kl.kldtmetadata.metadata;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.types.ModelType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author demo1
 * @version 1.0
 * @date 2019/10/15 23:01
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Deprecated
public class DataSchemaDefinition extends AspectDefinition {

    private List<FieldDefinition> fields = new ArrayList<>();

    public static DataSchemaDefinition from(String text) {
        return JSON.parseObject(text, DataSchemaDefinition.class);
    }

    public static DataSchemaDefinition fromJSON(JSONArray jsonArray) throws Exception {

        DataSchemaDefinition dataSchema = new DataSchemaDefinition();
        if (null == jsonArray) {

            return dataSchema;
        }

        int fieldCount = jsonArray.length();
        if (fieldCount <= 0) {

            return dataSchema;
        }

        for (int idx = 0; idx < fieldCount; idx++) {

            FieldDefinition field = FieldDefinition.fromJSON(jsonArray.getJSONObject(idx));
            dataSchema.addFieldDefinition(field);
        }

        return dataSchema;
    }

    private static boolean compare(DataSchemaDefinition ds1, DataSchemaDefinition ds2) {
        if (ds1.getFields().size() != ds2.getFields().size()) {
            return false;
        }
        for (FieldDefinition field : ds1.getFields()) {
            FieldDefinition field2 = ds2.getFieldDefinition(field.getCode());
            if (field2 == null) {
                return false;
            }
            if (StringUtils.equals(field2.getDataType(), field.getDataType())) {
                continue;
            }
            return false;
        }
        return true;
    }

    @Override
    public ModelType getModelType() {
        return ModelType.DataSchema;
    }

    public boolean hasField(String code) {
        if (null == fields || fields.isEmpty()) {
            return false;
        }
        for (FieldDefinition def : fields) {
            if (code.equals(def.getCode())) {
                return true;
            }
        }
        return false;
    }

    public void addFieldDefinition(FieldDefinition field) {
        fields.add(field);
    }

    public FieldDefinition getFieldDefinition(String code) {
        if (null == fields || fields.isEmpty()) {
            return null;
        }
        for (FieldDefinition def : fields) {
            if (code.equals(def.getCode())) {
                return def;
            }
        }
        return null;
    }

    public JSONArray toJSON() throws Exception {

        JSONArray jsonFields = new JSONArray();
        for (FieldDefinition field : fields) {

            JSONObject jsonField = field.toJSON();
            jsonFields.put(jsonField);
        }

        return jsonFields;
    }

    public boolean matches(DataSchemaDefinition ds1) {
        return compare(ds1, this);
    }

    @Override
    public DataSchemaDefinition clone() {
        DataSchemaDefinition td = new DataSchemaDefinition();
        for (FieldDefinition field : fields) {
            td.addFieldDefinition(field.clone());
        }
        return td;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DataSchemaDefinition that = (DataSchemaDefinition) o;
        return this.getCode().equals(that.getCode());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getCode());
    }
}


