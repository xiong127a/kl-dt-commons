package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.JTSGeometry;
import lombok.Data;
import lombok.Getter;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Point;

/**
 * @Author: wyt
 * @CreateTime: 2024-09-10  11:38
 * @Description: 点
 */
@Data
@Getter
public class BasicPoint implements IBasicType<BasicString, String>, Cloneable, JTSGeometry {
    private String _value = "";

    private Point point;

    public BasicPoint() {
    }

    public static void main(String[] args) {
        String string = "1,2";
        try {
            IBasicType newValue = DataType.convertToPrimitive(string, "Point");
            System.out.println(newValue.getValue());
            BasicPoint basicPoint = (BasicPoint) newValue;
            System.out.println(basicPoint.getPoint().toString());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public BasicPoint(String value) {
        this.setValue(value);
        this.point = createPoint(value);
    }

    public static BasicPoint convertFromObject(Object data) {
        if(!(data instanceof CharSequence)){
            return null;
        }
        String value = data.toString();
        return new BasicPoint(value);
    }

    private Point createPoint(String value){
        String[] array = value.split(",");
        if(array.length <= 1){
            return null;
        }
        double x = Double.parseDouble(array[0]);
        double y = Double.parseDouble(array[1]);
        return createPoint(x, y);
    }

    private Point createPoint(double x, double y){
        Coordinate coordinate = new Coordinate(x, y);
        return GEOMETRY_FACTORY.createPoint(coordinate);
    }

    @Override
    public IBasicType<BasicString, String> clone() {
        return new BasicPoint(_value);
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
        return DataType.POINT;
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
