package com.zb.kl.kldtmetadata.types.basictypes;

import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.JTSGeometry;
import lombok.Data;
import lombok.Getter;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

/**
 * @Author: Ray
 * @CreateTime: 2024-09-24  11:38
 * @Description: 几何对象
 * @Version: 1.0
 */
@Data
@Getter
public class BasicGeometry implements IBasicType<BasicString, String>, Cloneable, JTSGeometry {
    private String _value = "";

    private Geometry geometry;

    public BasicGeometry() {
    }

    public static void main(String[] args) {
        String string = "1,2;3,4";
        try {
            IBasicType newValue = DataType.convertToPrimitive(string, "Geometry");
            System.out.println(newValue.getValue());
            BasicGeometry basicPoint = (BasicGeometry) newValue;
            System.out.println(basicPoint.getGeometry().toString());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    public BasicGeometry(String value) throws ParseException {
        this.setValue(value);
        this.geometry = createGeometry(value);
    }

    public static BasicGeometry convertFromObject(Object data) throws ParseException {

//        if (data instanceof Geometry) {
//            return new BasicGeometry(((Geometry) data).toString());
//        }

        if(!(data instanceof CharSequence)){
            return null;
        }
        String value = data.toString();
        return new BasicGeometry(value);
    }

    private Geometry createGeometry(String singleGeometry) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        Geometry geom = reader.read(singleGeometry);
        return GEOMETRY_FACTORY.createGeometry(geom);
    }

    @Override
    public IBasicType<BasicString, String> clone() {
        try {
            return new BasicGeometry(_value);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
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
        return DataType.GEOMETRY;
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
