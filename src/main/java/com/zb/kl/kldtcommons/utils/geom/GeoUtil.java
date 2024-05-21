package com.zb.kl.kldtcommons.utils.geom;

import org.geotools.geometry.jts.JTSFactoryFinder;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

public class GeoUtil {

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();

    public static LineString buildLineString(Coordinate[] coordAry) {
        return GEOMETRY_FACTORY.createLineString(coordAry);
    }

    public static Point buildPoint(Coordinate coord) {
        return GEOMETRY_FACTORY.createPoint(coord);
    }

    /**
     * create a point by WKT
     *
     * @param singlePoint POINT (109.013388 32.715519)
     * @return
     * @throws ParseException
     */
    public static Point createPointByWKT(String singlePoint) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        return (Point) reader.read(singlePoint);
    }

    /**
     * create a line by WKT
     *
     * @param lineString LINESTRING(0 0, 2 0)
     * @return
     * @throws ParseException
     */
    public static LineString createLineByWKT(String lineString) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        return (LineString) reader.read(lineString);
    }

    /**
     * create a polygon(多边形) by WKT
     *
     * @param singlePolygon POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))
     * @return
     * @throws ParseException
     */
    public static Polygon createPolygonByWKT(String singlePolygon) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        return (Polygon) reader.read(singlePolygon);
    }

}
