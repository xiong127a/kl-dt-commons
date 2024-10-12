package com.zb.kl.kldtmetadata.types.basictypes;

import cn.hutool.core.util.ArrayUtil;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.JTSGeometry;
import lombok.Data;
import lombok.Getter;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Polygon;

/**
 * @Author: wyt
 * @CreateTime: 2024-09-10  11:38
 * @Description: 面
 */
@Data
@Getter
public class BasicPolygon implements IBasicType<BasicString, String>, Cloneable, JTSGeometry {
    private String _value = "";

    private Polygon polygon;

    public BasicPolygon() {
    }

    public static void main(String[] args) {
        String string = "1,2;3,4;5,6;7,8;9,10";
        try {
            IBasicType newValue = DataType.convertToPrimitive(string, "Polygon");
            System.out.println(newValue.getValue());
            BasicPolygon basicPoint = (BasicPolygon) newValue;
            System.out.println(basicPoint.getPolygon().toString());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public BasicPolygon(String value) {
        this.setValue(value);
        this.polygon = createPolygon(value);
    }

    public static BasicPolygon convertFromObject(Object data) {
        if(!(data instanceof CharSequence)){
            return null;
        }
        String value = data.toString();
        return new BasicPolygon(value);
    }

    private Polygon createPolygon(String value){
        String[] points = value.split(";");
        int length = points.length;
        if(length <= 2){
            return null;
        }
        if(!points[0].equals(points[length - 1])){
            points = ArrayUtil.append(points, points[0]);
        }
        Coordinate[] coords = createPolygon(points);
        return createPolygon(coords);
    }

    private Polygon createPolygon(Coordinate[] coordinates){
        return GEOMETRY_FACTORY.createPolygon(coordinates);
    }

    @Override
    public IBasicType<BasicString, String> clone() {
        return new BasicPolygon(_value);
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
        return DataType.POLYGON;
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
