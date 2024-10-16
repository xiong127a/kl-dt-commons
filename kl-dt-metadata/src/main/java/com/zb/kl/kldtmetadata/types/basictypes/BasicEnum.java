package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import org.jetbrains.annotations.NotNull;

public final class BasicEnum implements IBasicType<BasicEnum, String>, Cloneable {
    private String value = "";

    public BasicEnum() {
    }

    public BasicEnum(String val) {
        this.value = val;
    }

    public static BasicEnum convertFromObject(Object val) {
        if(!(val instanceof CharSequence)){
            return null;
        }
        String value = val.toString();
        return new BasicEnum(value);
    }

    @Override
    public IBasicType<BasicEnum, String> clone() {
        return new BasicEnum(this.value);
    }

    @Override
    public Object getSerializedValue() throws Exception {
        return this.value;
    }

    @Override
    public void setSerializedValue(String val) {
        this.value = val;
    }

    @Override
    public String getStringValue() {
        return this.value;
    }

    @Override
    public String getValue() {
        return this.value;
    }

    @Override
    public void setValue(String val) {
        this.value = val;
    }

    @Override
    public DataType getDataType() {
        return null;
    }

    @Override
    public int compareTo(@NotNull Object o) {
        return this.getValue().compareToIgnoreCase((String) o);
    }

    @Override
    public int compare(BasicEnum o1, BasicEnum o2) {
        return o1.getValue().compareToIgnoreCase(o2.getValue());
    }



    public static void main(String[] args) {
        String string = "1,2";
        try {
            IBasicType newValue = DataType.convertToPrimitive(string, "Enum");
            System.out.println(newValue.getValue());
            BasicEnum BasicEnum = (BasicEnum) newValue;
            System.out.println(BasicEnum.getStringValue());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

