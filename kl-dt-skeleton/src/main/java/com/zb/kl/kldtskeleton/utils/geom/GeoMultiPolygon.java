package com.zb.kl.kldtskeleton.utils.geom;

import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;

public class GeoMultiPolygon {
    public static Point centroid(MultiPolygon multiPolygon){
        return multiPolygon.getCentroid();
    }

    public static Point pointOnSurface(MultiPolygon multiPolygon){
        return multiPolygon.getInteriorPoint();
    }

    public static double area(MultiPolygon multiPolygon){
        return multiPolygon.getArea();
    }

    public static double areaInChina(MultiPolygon multiPolygon) throws FactoryException, TransformException {
        return albersConicEqualArea(multiPolygon, 25, 47, 105);
    }

    public static double albersConicEqualArea(MultiPolygon multiPolygon, double standard_Parallel_1, double standard_Parallel_2, double central_Meridian) throws FactoryException, TransformException {
        CoordinateReferenceSystem sourceCRS = CRS.decode("EPSG:4326", true); // WGS 84 经纬度
        CoordinateReferenceSystem targetCRS = GeoUtils.projAlbersConicEqualAreaCRS(standard_Parallel_1, standard_Parallel_2, central_Meridian);
        MathTransform transform = CRS.findMathTransform(sourceCRS, targetCRS);
        MultiPolygon polygonTarget = (MultiPolygon) JTS.transform(multiPolygon, transform);
        return polygonTarget.getArea();
    }

}
