package com.zb.kl.kldtcommons.types.basictypes;

import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;

import org.json.JSONObject;

import org.apache.commons.lang3.StringUtils;

public final class BasicDataSet implements IBasicType<BasicDataSet, DataSet>, Cloneable {

    private DataSet _dataSet;

    public BasicDataSet() {
        this._dataSet = new DataSet();
    }

    public BasicDataSet(DataSet dataSet) {
        this._dataSet = dataSet;
    }

    @Override
    public DataType getDataType() {
        return DataType.DATASET;
    }

    @Override
    public void setSerializedValue(DataSet var1) {
        this._dataSet = var1;
    }

    @Override
    public DataSet getValue() {
        return this._dataSet;
    }

    @Override
    public void setValue(DataSet value) {
        this._dataSet = value;
    }

    public int compareTo(Object value) {
        return this.compare(this.getValue(), (DataSet) value);
    }

    @Override
    public int compare(BasicDataSet v1, BasicDataSet v2) {
        return this.compare(v1.getValue(), v2.getValue());
    }

    public int compare(DataSet v1, DataSet v2) {
        int result = 0;
        if (!v1.getDataSchema().matches(v2.getDataSchema())) {
            result = 1;
        }
        if (result == 0) {

            result = v1.getRowCount().compareTo(v2.getRowCount());
        }
        return result;
    }

    public static BasicDataSet convertFromObject(Object data) throws Exception {

      if (data instanceof String) {

        if (StringUtils.isBlank((String) data)) {
          return new BasicDataSet();
        }

        //TODO:need fix the DataSet convert from JSON string
        //DataSet table = DataSet.fromJSON(JSONUtilities.readJSON((String) data));
        DataSet table = null;
        return new BasicDataSet(table);
      }
      if (data instanceof DataSet) {
        return new BasicDataSet((DataSet) data);
      }

      if (data instanceof JSONObject) {

        return new BasicDataSet(DataSet.fromJSON((JSONObject) data));
      }

      DataType.generateConversionException(data, DataType.DATASET);
      return null;
    }

    public BasicDataSet clone() {
        BasicDataSet object = new BasicDataSet(this._dataSet != null ? this._dataSet.clone() : null);
        return object;
    }

    @Override
    public String getStringValue() {

        try {
            //return this._dataSet != null ? JSONUtilities.writeJSON(this._dataSet.toJSON()) : "";
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public Object getSerializedValue() {
        return this.getStringValue();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof BasicDataSet) {
            BasicDataSet that = (BasicDataSet) obj;
            return this._dataSet == null && that._dataSet == null || this._dataSet != null && this._dataSet.equals(that._dataSet);
        }
        return false;
    }

    public int hashCode() {
        if (this._dataSet == null) {
            return 0;
        }
        return this._dataSet.hashCode();
    }

}

