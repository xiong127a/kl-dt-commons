package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.LinkedList;
import java.util.List;

/**
 *
 * @author wangxy
 * @since 2024-05-22
 */
public class BasicArray<E> implements IBasicType<BasicArray<E>, List<E>>, Cloneable {

    private final DataType type;
    private List<E> values = new LinkedList<>();

    public BasicArray(DataType dataType) {
        type = dataType;
    }

    public BasicArray(List<E> values, DataType dataType) {
        this.values = values;
        type = dataType;
    }

    public static <E> BasicArray<E> convertFromObject(Object data, DataType elementType, Class<E> elementClass) throws Exception {

        boolean isMatched = false;
        List<Object> originData = null;
        if (data instanceof JSONObject jsonObject) {

            JSONArray jsonArray = jsonObject.getJSONArray("arrays");
            if (null != jsonArray) {

                originData = jsonArray.toList();
            }

            isMatched = true;

        } else if (data instanceof JSONArray) {

            originData = ((JSONArray) data).toList();
            isMatched = true;
        } else if (data instanceof List) {

            originData = (List) data;
            isMatched = true;
        } else if (data instanceof String) {

            if (!StringUtils.isBlank((String) data)) {

                JSONArray jsonArray = JSONUtilities.readJSONArray((String) data);
                originData = jsonArray.toList();
            }

            isMatched = true;
        }

        if (!isMatched) {

            DataType.generateConversionException(data, elementType);
        }

        if (null == originData || originData.isEmpty()) {

            return new BasicArray<E>(elementType);
        }

        List<E> result = new LinkedList<>();
        for (Object elem : originData) {

            if (null == elem) {

                result.add(null);
                continue;
            }

            result.add(elementClass.cast(
                    DataType.convertToPrimitive(elem, elementType).getValue()));
        }

        return new BasicArray<E>(result, elementType);
    }

    @Override
    public DataType getDataType() {
        return type;
    }

    @Override
    public List<E> getValue() {
        return this.values;
    }

    @Override
    public void setValue(List<E> values) {
        this.values = values;
    }

    @Override
    public BasicArray<E> clone() {

        if (null == values) {

            return null;
        }
        if (values.isEmpty()) {

            return new BasicArray<E>(type);
        }

        try {


            JSONArray jsonArray = new JSONArray(values);

            return new BasicArray<E>((List<E>) jsonArray.toList(), type);
        } catch (Exception e) {

            return this;
        }
    }

    public int compareTo(Object value) {
        return this.compare(this.getValue(), (List<E>) value);
    }

    @Override
    public int compare(BasicArray<E> v1, BasicArray<E> v2) {
        return this.compare(v1.getValue(), v2.getValue());
    }

    public int compare(List<E> v1, List<E> v2) {
        int result = -1;
        if (v1 != null && v2 != null) {
            if (v1.equals(v2)) {
                return 0;
            }
        } else if (v1 == null && v2 == null) {
            result = 0;
        }
        return result;
    }

    @Override
    public String getStringValue() {
        try {
            return this.values == null ? null : new JSONArray(this.values).toString();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return getStringValue();
    }

    @Override
    public Object getSerializedValue() {
        return this.getStringValue();
    }

    @Override
    public void setSerializedValue(List<E> var1) {

        this.values = var1;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicArray that) {
            if (this.values == null && that.values == null) {
                return true;
            }
            if (this.values == null || that.values == null) {
                return false;
            }
            return this.values.equals(that.values);
        }
        return false;
    }

    public int hashCode() {
        if (this.values == null) {
            return 0;
        }
        return this.values.toString().hashCode();
    }

}

