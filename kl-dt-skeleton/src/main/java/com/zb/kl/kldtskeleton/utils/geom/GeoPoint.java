package com.zb.kl.kldtskeleton.utils.geom;

import org.locationtech.jts.algorithm.Length;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.impl.CoordinateArraySequence;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.operation.TransformException;

public class GeoPoint {

    private static GeometryFactory factory = new GeometryFactory();

    public static double X(Point point){
        return point.getCoordinate().getX();
    }

    public static double Y(Point point){
        return point.getCoordinate().getY();
    }

    public static double Z(Point point){
        return point.getCoordinate().getZ();
    }

    /**
     * 计算两个点之间的投影距离
     * @param point  第一个点位 单位：度
     * @param other  第二个点位 单位：度
     * @return 返回值单位：米
     * @throws FactoryException
     * @throws TransformException
     */
    public static double distanceMeters(Point point, Point other) throws FactoryException, TransformException {
        return Length.ofLine(new CoordinateArraySequence(new Coordinate[]{((Point) GeoUtils.projEquidistantGeometry(point)).getCoordinate(), ((Point) GeoUtils.projEquidistantGeometry(other)).getCoordinate()}));
    }

    /**
     * 等角航线距离
     * @return
     */
    public static double rhumbDistance(Point point, Point other){
        return SphericalUtils.rhumbDistanceTo(point.getCoordinate(), other.getCoordinate());
    }

    /**
     * 大圆航线距离
     * @return
     */
    public static double greatCircleDistance(Point point, Point other){
        return SphericalUtils.distanceTo(point.getCoordinate(), other.getCoordinate());
    }

    /**
     * 已知一点计算距离该点[distance]距离，方位角[bearing]的点位。
     * @param point
     * @param distance
     * @param bearing
     * @return
     */
    public static Point greatCircleDestinationPoint(Point point, double distance, double bearing){
        Coordinate coordinate = SphericalUtils.destinationPoint(point.getCoordinate(), distance, bearing);
        return factory.createPoint(coordinate);

    }

    /**
     * 计算两点之间的结束方位角，该计算方式是基于大圆航线计算。
     * @param point
     * @param other
     * @return
     */
    public static double initialBearing(Point point, Point other){
        return SphericalUtils.initialBearingTo(point.getCoordinate(), other.getCoordinate());
    }

    /**
     * 计算两点之间的起始方位角，该计算方式是基于大圆航线计算。
     * @param point
     * @param other
     * @return
     */
    public static double finalBearing(Point point, Point other){
        return SphericalUtils.finalBearingTo(point.getCoordinate(), other.getCoordinate());
    }

    /**
     * 计算两点之间的方位角
     * @param point
     * @param other
     * @return
     */
    public static double rhumbBearing(Point point, Point other){
        return SphericalUtils.rhumbBearingTo(point.getCoordinate(), other.getCoordinate());
    }

    /**
     * 已知一点计算距离该点[distance]距离，起始方位角[bearing]的点位，该计算方式基于等角航线进行计算。
     * @param point
     * @param distance
     * @param bearing
     * @return
     */
    public static Point rhumbDestinationPoint(Point point, double distance, double bearing){
        Coordinate coordinate = SphericalUtils.rhumbDestinationPoint(point.getCoordinate(), distance, bearing);
        return factory.createPoint(coordinate);
    }

}
