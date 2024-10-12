package com.zb.kl.kldtskeleton.utils.geom;

import org.locationtech.jts.geom.*;
import org.locationtech.jts.linearref.LengthLocationMap;
import org.locationtech.jts.linearref.LinearLocation;
import org.locationtech.jts.linearref.LocationIndexedLine;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.operation.TransformException;

public class GeoLineString {

    private static GeometryFactory factory = new GeometryFactory();

    /**
     * 计算线段长度，返回值单位与输入输入参数单位保持一致
     * @param linestring
     * @return
     */
    public static double length(LineString linestring) {
        return linestring.getLength();
    }

    public static Point startPoint(LineString linestring) {
        return linestring.getStartPoint();
    }

    public static Point endPoint(LineString linestring) {
        return linestring.getEndPoint();
    }

    public static boolean isRing(LineString linestring) {
        return linestring.isRing();
    }

    public static int numPoints(LineString linestring) {
        return linestring.getNumPoints();
    }

    public static Point pointN(LineString linestring, int pointN) {
        return linestring.getPointN(pointN);
    }

    public static LineString reverse(LineString linestring) {
        return (LineString) linestring.reverse();
    }

    /**
     * 等距投影后的线段长度
     * @param linestring  单位：度
     * @return   单位：米
     * @throws FactoryException
     * @throws TransformException
     */
    public static double equidistantProjLength(LineString linestring) throws FactoryException, TransformException {
        return GeoUtils.projEquidistantGeometry(linestring).getLength();
    }

    /**
     * 计算从多段线起点起length长度的点位
     * @param linestring
     * @param length
     * @return
     */
    public static Point lengthOnLineString(LineString linestring, double length) throws FactoryException, TransformException {
        Geometry prj_geometry = GeoUtils.projEquidistantGeometry(linestring);
        LocationIndexedLine locationIndexedLine = new LocationIndexedLine(prj_geometry);
        LinearLocation linearLocation = LengthLocationMap.getLocation(prj_geometry, length);
        Coordinate result = locationIndexedLine.extractPoint(linearLocation);
        return (Point)GeoUtils.rvtProjEquidistantGeometry(factory.createPoint(result));
    }

    /**
     * 计算两点之间的子线段
     * @param linestring
     * @param startPoint
     * @param endPoint
     * @return
     */
    public static Geometry extractLine(LineString linestring, Coordinate startPoint, Coordinate endPoint) {
        LocationIndexedLine lil = new LocationIndexedLine(linestring);
        LinearLocation start = lil.indexOf(startPoint);
        LinearLocation end = lil.indexOf(endPoint);
        return lil.extractLine(start, end);
    }
}
