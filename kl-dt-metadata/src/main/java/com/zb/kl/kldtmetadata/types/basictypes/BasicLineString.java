package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.JTSGeometry;
import lombok.Data;
import lombok.Getter;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.LineString;

/**
 * @Author: wyt
 * @CreateTime: 2024-09-10  11:38
 * @Description: 线
 */
@Data
@Getter
public class BasicLineString implements IBasicType<BasicString, String>, Cloneable, JTSGeometry {
    private String _value = "";

    private LineString lineString;

    public BasicLineString() {
    }

    public static void main(String[] args) {
        String string = "1,2;3,4";
        try {
            IBasicType newValue = DataType.convertToPrimitive(string, "LineString");
            System.out.println(newValue.getValue());
            BasicLineString basicPoint = (BasicLineString) newValue;
            System.out.println(basicPoint.getLineString().toString());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    public BasicLineString(String value) {
        this.setValue(value);
        this.lineString = createLineString(value);
    }

    public static BasicLineString convertFromObject(Object data) {
        if(!(data instanceof CharSequence)){
            return null;
        }
        String value = data.toString();
        return new BasicLineString(value);
    }

    private LineString createLineString(String value){
        String[] points = value.split(";");
        int length = points.length;
        if(length <= 1){
            return null;
        }
        Coordinate[] coords = createPolygon(points);
        return createLineString(coords);
    }

    private LineString createLineString(Coordinate[] coordinates){
        return GEOMETRY_FACTORY.createLineString(coordinates);
    }

    @Override
    public IBasicType<BasicString, String> clone() {
        return new BasicLineString(_value);
    }

    @Override
    public Object getSerializedValue() throws Exception {
        return this._value;
    }

    @Override
    public void setSerializedValue(String var1) {
        this._value = var1;
    }

    @Override
    public String getStringValue() {
        return this._value;
    }

    @Override
    public String getValue() {
        return this._value;
    }

    @Override
    public void setValue(String var1) {
        this._value = var1;
    }

    @Override
    public DataType getDataType() {
        return DataType.LINESTRING;
    }

    @Override
    public int compareTo(Object value) {
        return this.getValue().compareToIgnoreCase((String) value);
    }

    @Override
    public int compare(BasicString v1, BasicString v2) {
        return v1.getValue().compareToIgnoreCase(v2.getValue());
    }
}
