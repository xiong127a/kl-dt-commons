package com.zb.kl.kldtskeleton.join.trj;

import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;

/**
 * 投影工具类
 * projEquidistantGeometry: 等距投影转换，将WGS84大地坐标转换为WGS84/World Equidistant Cylindrical投影坐标
 * projEquidistantRervtGeometry： 等距投影逆转换，将WGS84/World Equidistant Cylindrical投影坐标转换为WGS84大地坐标
 */
public class ProjTools {
    /**
     * EPSG:4087
     * Center coordinates:
     * 0.0 0.0
     * Projected bounds:
     * -20037508.34 -10018754.17
     * 20037508.34 10018754.17
     * WGS84 bounds:
     * -180.0 -90.0
     * 180.0 90.0
     *
     * @param geometry WGS84->WGS84/World Equidistant Cylindrical
     * @return
     */
    public static Geometry projEquidistantGeometry(Geometry geometry) throws FactoryException, TransformException {
        CoordinateReferenceSystem sourceCRS = CRS.decode("EPSG:4326"); // WGS 84 经纬度
        CoordinateReferenceSystem targetCRS = CRS.decode("EPSG:4087"); // WGS 84 等距圆柱投影
        MathTransform transform = CRS.findMathTransform(sourceCRS, targetCRS);
        return JTS.transform(geometry, transform);
    }

    /**
     * WGS84/World Equidistant Cylindrical->WGS84
     *
     * @param geometry
     * @return
     */
    public static Geometry projEquidistantRervtGeometry(Geometry geometry) throws FactoryException, TransformException {
        CoordinateReferenceSystem sourceCRS = CRS.decode("EPSG:4087"); // WGS 84 等距圆柱投影
        CoordinateReferenceSystem targetCRS = CRS.decode("EPSG:4326"); // WGS 84 经纬度
        MathTransform transform = CRS.findMathTransform(sourceCRS, targetCRS);
        return JTS.transform(geometry, transform);
    }

    public static void main(String[] args) throws FactoryException, TransformException {
        GeometryFactory factory = new GeometryFactory();
        Point aPoint = (Point) ProjTools.projEquidistantGeometry(factory.createPoint(new Coordinate(180, 90)));
        Coordinate aStartPt = new Coordinate(aPoint.getX(), aPoint.getY());
        System.out.println(aStartPt);

        Point bPoint = (Point) ProjTools.projEquidistantGeometry(factory.createPoint(new Coordinate(126, 0)));
        Coordinate bStartPt = new Coordinate(bPoint.getX(), bPoint.getY());

        double dis = Math.sqrt(Math.pow(bPoint.getX() - aPoint.getX(), 2) + Math.pow(bPoint.getY() - aPoint.getY(), 2));
        System.out.println(dis);
    }

}
