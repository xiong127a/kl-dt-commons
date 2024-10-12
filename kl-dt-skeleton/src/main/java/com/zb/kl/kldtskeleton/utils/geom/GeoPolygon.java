package com.zb.kl.kldtskeleton.utils.geom;

import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;

public class GeoPolygon {
    public static Point centroid(Polygon polygon) {
        return polygon.getCentroid();
    }

    public static Point pointOnSurface(Polygon polygon) {
        return polygon.getInteriorPoint();
    }

    public static double area(Polygon polygon) {
        return polygon.getArea();
    }


    public static LineString exteriorRing(Polygon polygon) {
        return polygon.getExteriorRing();
    }

    public static int numInteriorRing(Polygon polygon) {
        return polygon.getNumInteriorRing();
    }

    public static LineString interiorRingN(Polygon polygon, int N) {
        return polygon.getInteriorRingN(N);
    }
    public static double areaInChina(Polygon polygon) throws FactoryException, TransformException {
        return albersConicEqualArea(polygon, 25, 47, 105);
    }

    public static double albersConicEqualArea(Polygon polygon, double standard_Parallel_1, double standard_Parallel_2, double central_Meridian) throws FactoryException, TransformException {
        CoordinateReferenceSystem sourceCRS = CRS.decode("EPSG:4326", true); // WGS 84 经纬度
        CoordinateReferenceSystem targetCRS = GeoUtils.projAlbersConicEqualAreaCRS(standard_Parallel_1, standard_Parallel_2, central_Meridian);
        MathTransform transform = CRS.findMathTransform(sourceCRS, targetCRS);
        Polygon polygonTarget = (Polygon) JTS.transform(polygon, transform);
        return polygonTarget.getArea();
    }
}
