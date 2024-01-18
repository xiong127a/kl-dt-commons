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
public class DataSchemaDocument extends BaseDocument implements Cloneable {
    //private String name;

    private List<FieldDocument> fields = new ArrayList<>();

    public List<FieldDocument> getFields() {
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
        for (FieldDocument doc : fields) {
            if (name.equals(doc.getName())) {
                return true;
            }
        }
        return false;
    }

    public void addFieldDefinition(FieldDocument field) {
        fields.add(field);
    }

    public FieldDocument getFieldDefinition(String name) {
        if (null == fields || fields.isEmpty()) {
            return null;
        }
        for (FieldDocument doc : fields) {
            if (name.equals(doc.getName())) {
                return doc;
            }
        }
        return null;
    }

    public boolean matches(DataSchemaDocument ds1) {
        return compare(ds1, this);
    }

    private static boolean compare(DataSchemaDocument ds1, DataSchemaDocument ds2) {
        if (ds1.getFields().size() != ds2.getFields().size()) {
            return false;
        }
        for (FieldDocument field : ds1.getFields()) {
            FieldDocument field2 = ds2.getFieldDefinition(field.getName());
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
    public DataSchemaDocument clone() {
        DataSchemaDocument td = new DataSchemaDocument();
        for (FieldDocument field : fields) {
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
        DataSchemaDocument that = (DataSchemaDocument) o;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}


