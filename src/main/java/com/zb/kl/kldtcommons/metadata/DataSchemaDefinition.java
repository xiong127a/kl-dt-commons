package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.ModelType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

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
public class DataSchemaDefinition extends BaseDefinition implements Cloneable {
    //private String name;

    private List<FieldDefinition> fields = new ArrayList<>();

    public List<FieldDefinition> getFields() {
        return fields;
    }

    @Override
    public ModelType getModelType() {
        return ModelType.DataSchema;
    }

    public boolean hasField(String name) {
        if (null == fields || fields.isEmpty()) {
            return false;
        }
        for (FieldDefinition def : fields) {
            if (name.equals(def.getName())) {
                return true;
            }
        }
        return false;
    }

    public void addFieldDefinition(FieldDefinition field) {
        fields.add(field);
    }

    public FieldDefinition getFieldDefinition(String name) {
        if (null == fields || fields.isEmpty()) {
            return null;
        }
        for (FieldDefinition def : fields) {
            if (name.equals(def.getName())) {
                return def;
            }
        }
        return null;
    }

    public boolean matches(DataSchemaDefinition ds1) {
        return compare(ds1, this);
    }

    private static boolean compare(DataSchemaDefinition ds1, DataSchemaDefinition ds2) {
        if (ds1.getFields().size() != ds2.getFields().size()) {
            return false;
        }
        for (FieldDefinition field : ds1.getFields()) {
            FieldDefinition field2 = ds2.getFieldDefinition(field.getName());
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
        return this.getName().equals(that.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getName());
    }
}


