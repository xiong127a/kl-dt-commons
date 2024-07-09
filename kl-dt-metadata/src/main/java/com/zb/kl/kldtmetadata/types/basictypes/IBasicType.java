package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;

import java.io.Serializable;
import java.util.Comparator;

public interface IBasicType<T, JT> extends Comparable, Comparator<T>, Serializable {

    IBasicType<T, JT> clone();

    Object getSerializedValue() throws Exception;

    void setSerializedValue(JT var1);

    String getStringValue();

    JT getValue();

    void setValue(JT var1);

    DataType getDataType();
}

