package com.zb.kl.kldtmetadata.types;

import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.WKTReader;

import java.io.StringWriter;

public interface JTSGeometry {

    GeometryFactory GEOMETRY_FACTORY = JTSFactoryFinder.getGeometryFactory();

    default String wktToGeoJson(String wkt) {
        String json = null;
        try {
            WKTReader reader = new WKTReader();
            Geometry geometry = reader.read(wkt);
            StringWriter writer = new StringWriter();
            GeometryJSON g = new GeometryJSON(10);
            g.write(geometry, writer);
            json = writer.toString();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return json;
    }

    default Coordinate[] createPolygon(String[] points){
        int length = points.length;
        Coordinate[] coords = new Coordinate[length];
        for(int i = 0; i < length; i++){
            String point = points[i];
            if(point.isEmpty()){
                continue;
            }
            String[] array = point.split(",");
            double x = Double.parseDouble(array[0]);
            double y = Double.parseDouble(array[1]);
            coords[i] = new Coordinate(x, y);
        }
        return coords;
    }
}
