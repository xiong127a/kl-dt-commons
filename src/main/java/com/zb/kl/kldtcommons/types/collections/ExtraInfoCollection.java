package com.zb.kl.kldtcommons.types.collections;

import com.zb.kl.kldtcommons.common.utils.JSONUtilities;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.basictypes.*;
import com.zb.kl.kldtcommons.types.constants.ExtraInfos;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

import java.util.Map;

public final class ExtraInfoCollection extends KVCollection {

    private static final String NOT_OPERATOR = "!";

    public IBasicType getExtraInfo(String extraInfoName) {
        return this.getPrimitive(extraInfoName);
    }

    public IBasicType getDefaultValueExtraInfo() {
        if (this.containsKey("defaultValue")) {
            return (IBasicType) this.get("defaultValue");
        }
        return null;
    }

    public Boolean getBooleanExtraInfo(String extraInfoName) {
        return this.getBooleanExtraInfo(extraInfoName, Boolean.FALSE);
    }

    public Boolean getBooleanExtraInfo(String extraInfoName, Boolean defaultValue) {
        IBasicType value = this.getExtraInfo(extraInfoName);
        if (value != null && value instanceof BasicBoolean) {
            return (Boolean) value.getValue();
        }
        return defaultValue;
    }

    public Integer getIntegerExtraInfo(String extraInfoName) {
        return this.getIntegerExtraInfo(extraInfoName, null);
    }

    public Integer getIntegerExtraInfo(String extraInfoName, Integer defaultValue) {
        IBasicType value = this.getExtraInfo(extraInfoName);
        if (value != null && value instanceof BasicDouble) {
            return ((Number) value.getValue()).intValue();
        }
        return defaultValue;
    }

    public Long getLongExtraInfo(String extraInfoName) {
        return this.getLongExtraInfo(extraInfoName, null);
    }

    public Long getLongExtraInfo(String extraInfoName, Long defaultValue) {
        IBasicType value = this.getExtraInfo(extraInfoName);
        if (value != null && value instanceof BasicDouble) {
            return ((Number) value.getValue()).longValue();
        }
        return defaultValue;
    }

    public DataSet getDataSetExtraInfo(String extraInfoName) {
        return this.getDataSetExtraInfo(extraInfoName, null);
    }

    public DataSet getDataSetExtraInfo(String extraInfoName, DataSet defaultValue) {
        IBasicType value = this.getExtraInfo(extraInfoName);
        if (value != null && value instanceof BasicDataSet) {
            return (DataSet) value.getValue();
        }
        return defaultValue;
    }

    public Double getDoubleExtraInfo(String extraInfoName) {
        return this.getDoubleExtraInfo(extraInfoName, null);
    }

    public Double getDoubleExtraInfo(String extraInfoName, Double defaultValue) {
        IBasicType value = this.getExtraInfo(extraInfoName);
        if (value != null && value instanceof BasicDouble) {
            return (Double) value.getValue();
        }
        return defaultValue;
    }

    public boolean hasExtraInfo(String extraInfoName) {
        return this.containsKey(extraInfoName);
    }

    public String getStringExtraInfo(String extraInfoName) {
        return this.getStringExtraInfo(extraInfoName, null);
    }

    public String getStringExtraInfo(String extraInfoName, String defaultValue) {
        IBasicType value = this.getExtraInfo(extraInfoName);
        if (value != null) {
            if (value instanceof BasicString) {
                return (String) value.getValue();
            }
            return value.getStringValue();
        }
        return defaultValue;
    }

    public void setIntegerExtraInfo(String extraInfoName, Integer value) {
        this.put(extraInfoName, new BasicDouble((Number) value));
    }

    public void setDoubleExtraInfo(String extraInfoName, Double value) {
        this.put(extraInfoName, new BasicDouble((Number) value));
    }

    public void setStringExtraInfo(String extraInfoName, String value) {
        this.put(extraInfoName, new BasicString(value));
    }

    public void setBooleanExtraInfo(String extraInfoName, Boolean value) {
        this.put(extraInfoName, new BasicBoolean(value));
    }

    public static ExtraInfoCollection fromString(String serializedExtraInfos) throws Exception {
        ExtraInfoCollection extraInfos = new ExtraInfoCollection();
        if (StringUtils.isBlank(serializedExtraInfos)) {
            String[] sExtraInfos;
            for (String sExtraInfo : sExtraInfos = serializedExtraInfos.split(";")) {
                try {
                    String[] sParts = sExtraInfo.trim().split(":", 2);
                    if (sParts.length <= 0) {
                        continue;
                    }
                    String extraInfoName = sParts[0].trim();
                    IBasicType<BasicBoolean, Boolean> value = null;
                    value = sParts.length == 1 ? new BasicBoolean(true) : DataType.convertToPrimitive(sParts[1].trim(), ExtraInfos.getExtraInfoType(extraInfoName));
                    extraInfos.put(extraInfoName, value);
                } catch (Exception eParse) {
                    throw new Exception("Error parsing extraInfo : " + sExtraInfo);
                }
            }
        }
        return extraInfos;
    }

    public static ExtraInfoCollection fromArray(String[] sExtraInfos, DataType dataType) throws Exception {
        ExtraInfoCollection extraInfos = new ExtraInfoCollection();
        for (String sExtraInfo : sExtraInfos) {
            try {
                String[] sParts = sExtraInfo.trim().split(":", 2);
                if (sParts.length <= 0) {
                    continue;
                }
                String extraInfoName = sParts[0].trim();
                IBasicType value = null;
                value = sParts.length == 1 ? (ExtraInfos.isTypeSpecific(extraInfoName) ? DataType.getDefault(dataType) : new BasicString("")) : (ExtraInfos.isTypeSpecific(extraInfoName) ? DataType.convertToPrimitive(sParts[1].trim(), dataType) : DataType.convertToPrimitive(sParts[1].trim(), ExtraInfos.getExtraInfoType(extraInfoName)));
                extraInfos.put(extraInfoName, value);
            } catch (Exception eParse) {
                throw new Exception("Error parsing extraInfo : " + sExtraInfo);
            }
        }
        return extraInfos;
    }


    public JSONObject toJSON() throws Exception {

        JSONObject jsonExtraInfos = JSONUtilities.createJSON();
        for (Map.Entry<String, IBasicType> entry : this.entrySet()) {
            String extraInfoName = entry.getKey();
            IBasicType primitiveType = entry.getValue();
            if (null == primitiveType) {
                continue;
            }
            Object value = primitiveType.getSerializedValue();
            jsonExtraInfos.put(extraInfoName, value);
        }
        return jsonExtraInfos;
    }

    @Override
    public String toString() {
        StringBuilder sbExtraInfos = new StringBuilder();
        boolean bFirst = true;
        for (String extraInfoName : this.keySet()) {
            if (!bFirst) {
                sbExtraInfos.append(";");
            } else {
                bFirst = false;
            }
            sbExtraInfos.append(extraInfoName);
            sbExtraInfos.append(":");
            sbExtraInfos.append(this.get(extraInfoName).getStringValue());
        }
        return sbExtraInfos.toString();
    }

    public Object getValue(String extraInfoName, DataType alternativeType) {

        DataType dataType = ExtraInfos.ALL_EXTRA_INFOS.get(extraInfoName);
        if (dataType == null || extraInfoName.equals("defaultValue")) {
            dataType = alternativeType;
        }

        switch (dataType) {
            case BOOLEAN:
                return this.getBooleanExtraInfo(extraInfoName);
            case DOUBLE:
                return this.getDoubleExtraInfo(extraInfoName);
            case INT:
                return this.getIntegerExtraInfo(extraInfoName);
            case LONG:
                return this.getLongExtraInfo(extraInfoName);
            default:
                return this.getStringExtraInfo(extraInfoName);
        }
    }

    public boolean matches(ExtraInfoCollection extraInfosToCompare) {
        if (extraInfosToCompare == null) {
            return true;
        }
        if (extraInfosToCompare.size() == 0) {
            return true;
        }
        for (String extraInfoName : extraInfosToCompare.keySet()) {
            String extraInfoValue = extraInfosToCompare.get(extraInfoName).getStringValue();
            String[] comparisonValues = extraInfoValue.split(";");
            boolean bFoundMatch = false;
            for (String valueToCompare : comparisonValues) {
                BasicString comparisonValue;
                if (valueToCompare.startsWith(NOT_OPERATOR)) {
                    comparisonValue = new BasicString(valueToCompare.substring(1));
                    try {
                        if (comparisonValue.compareTo(this.getValue(extraInfoName, comparisonValue.getDataType()).toString()) == 0) {
                            continue;
                        }
                        bFoundMatch = true;
                    } catch (Exception exception) {
                        //noop
                    }

                    continue;
                }
                comparisonValue = new BasicString(valueToCompare);
                try {
                    if (comparisonValue.compareTo(this.getValue(extraInfoName, comparisonValue.getDataType()).toString()) != 0) {
                        continue;
                    }
                    bFoundMatch = true;
                } catch (Exception exception) {
                    // empty catch block
                }
            }
            if (bFoundMatch) {
                continue;
            }
            return false;
        }
        return true;
    }

}

