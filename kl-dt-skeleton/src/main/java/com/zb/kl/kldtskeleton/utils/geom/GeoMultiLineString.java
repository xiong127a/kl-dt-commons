package com.zb.kl.kldtskeleton.utils.geom;

import org.locationtech.jts.geom.*;
import org.locationtech.jts.linearref.LengthLocationMap;
import org.locationtech.jts.linearref.LinearLocation;
import org.locationtech.jts.linearref.LocationIndexedLine;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.operation.TransformException;

public class GeoMultiLineString {

    private static GeometryFactory factory = new GeometryFactory();

    public static boolean isClose(MultiLineString multiLineString){
        return multiLineString.isClosed();
    }

    public static double length(MultiLineString multiLineString){
        return multiLineString.getLength();
    }

    /**
     * 等距投影后的线段长度
     * @param multiLineString  单位：度
     * @return   单位：米
     * @throws FactoryException
     * @throws TransformException
     */
    public static double equidistantProjLength(MultiLineString multiLineString) throws FactoryException, TransformException {
        return GeoUtils.projEquidistantGeometry(multiLineString).getLength();
    }

    /**
     * 计算从多段线起点起length长度的点位
     * @param multiLineString
     * @param length
     * @return
     */
    public static Point lengthOnLineString(MultiLineString multiLineString, double length) throws FactoryException, TransformException {
        Geometry prj_geometry = GeoUtils.projEquidistantGeometry(multiLineString);
        LocationIndexedLine locationIndexedLine = new LocationIndexedLine(prj_geometry);
        LinearLocation linearLocation = LengthLocationMap.getLocation(prj_geometry, length);
        Coordinate result = locationIndexedLine.extractPoint(linearLocation);
        return (Point)GeoUtils.rvtProjEquidistantGeometry(factory.createPoint(result));
    }

    /**
     * 计算两点之间的子线段
     * @param multiLineString
     * @param startPoint
     * @param endPoint
     * @return
     */
    public static Geometry extractLine(MultiLineString multiLineString, Coordinate startPoint, Coordinate endPoint) {
        LocationIndexedLine lil = new LocationIndexedLine(multiLineString);
        LinearLocation start = lil.indexOf(startPoint);
        LinearLocation end = lil.indexOf(endPoint);
        return lil.extractLine(start, end);
    }
}
