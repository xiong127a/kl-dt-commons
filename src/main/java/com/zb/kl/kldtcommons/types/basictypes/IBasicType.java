package com.zb.kl.kldtcommons.types.basictypes;

import com.zb.kl.kldtcommons.types.DataType;

import java.io.Serializable;
import java.util.Comparator;

public interface IBasicType<T, JT> extends Comparable, Comparator<T>, Serializable {

    IBasicType<T, JT> clone();

    Object getSerializedValue() throws Exception;

    String getStringValue();

    JT getValue();

    void setValue(JT var1);

    DataType getDataType();

    void setSerializedValue(JT var1);
}

