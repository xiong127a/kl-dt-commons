package com.zb.kl.kldmetadata.types.basictypes;

import com.zb.kl.kldmetadata.types.DataType;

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

