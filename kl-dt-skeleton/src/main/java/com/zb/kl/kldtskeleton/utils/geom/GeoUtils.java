package com.zb.kl.kldtskeleton.utils.geom;

import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;

public class GeoUtils {

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();

    public static Polygon buildPolygon(Coordinate[] coordAry) {
        return GEOMETRY_FACTORY.createPolygon(coordAry);
    }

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
     * create multiPoint by wkt
     *
     * @param points MULTIPOINT(109.013388 32.715519,119.32488 31.435678)
     * @return
     */
    public static MultiPoint createMulPointByWKT(String points) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        return (MultiPoint) reader.read(points);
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
     * create multiLine by WKT
     *
     * @param multiLine MULTILINESTRING((0 0, 2 0),(1 1,2 2))
     * @return
     * @throws ParseException
     */
    public static MultiLineString createMLineByWKT(String multiLine) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        return (MultiLineString) reader.read(multiLine);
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

    /**
     * create multi polygon by wkt
     *
     * @param multiPolygons MULTIPOLYGON(((40 10, 30 0, 40 10, 30 20, 40 10),(30 10, 30 0, 40 10, 30 20, 30 10)))
     * @return
     * @throws ParseException
     */
    public static MultiPolygon createMulPolygonByWKT(String multiPolygons) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        return (MultiPolygon) reader.read(multiPolygons);
    }

    /**
     * create a Geometry by WKT
     *
     * @param singleGeometry POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))
     * @return
     * @throws ParseException
     */
    public static Geometry createGeometryByWKT(String singleGeometry) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        return reader.read(singleGeometry);
    }

    /**
     * create a Coordinate by WKT
     *
     * @param singlePoint POINT (109.013388 32.715519)
     * @return
     * @throws ParseException
     */
    public static Coordinate createCoordinateByWKT(String singlePoint) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        Geometry geom = reader.read(singlePoint);
        return geom.getCoordinate();
    }

    /**
     * create a Coordinates by WKT
     *
     * @param singleGeometry
     * LINESTRING(0 0, 2 0)
     * MultiLineString
     * POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))
     * MultiPolygon
     * @return
     * @throws ParseException
     */
    public static Coordinate[] createCoordinatesByWKT(String singleGeometry) throws ParseException {
        WKTReader reader = new WKTReader(GEOMETRY_FACTORY);
        Geometry geom = reader.read(singleGeometry);
        return geom.getCoordinates();
    }

    /**
     * 等距投影转换，将WGS84大地坐标转换为WGS84/World Equidistant Cylindrical投影坐标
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
        CoordinateReferenceSystem sourceCRS = CRS.decode("EPSG:4326", true); // WGS 84 经纬度
        CoordinateReferenceSystem targetCRS = CRS.decode("EPSG:4087", true); // WGS 84 等距圆柱投影
        MathTransform transform = CRS.findMathTransform(sourceCRS, targetCRS);
        return JTS.transform(geometry, transform);
    }

    /**
     * 等距投影逆转换，将WGS84/World Equidistant Cylindrical投影坐标转换为WGS84大地坐标
     * WGS84/World Equidistant Cylindrical->WGS84
     *
     * @param geometry
     * @return
     */
    public static Geometry rvtProjEquidistantGeometry(Geometry geometry) throws FactoryException, TransformException {
        CoordinateReferenceSystem sourceCRS = CRS.decode("EPSG:4087", true); // WGS 84 等距圆柱投影
        CoordinateReferenceSystem targetCRS = CRS.decode("EPSG:4326", true); // WGS 84 经纬度
        MathTransform transform = CRS.findMathTransform(sourceCRS, targetCRS);
        return JTS.transform(geometry, transform);
    }

    /**
     * 创建一个Albers等积投影坐标系
     *
     * @param standard_Parallel_1
     * @param standard_Parallel_2
     * @param central_Meridian
     * @return
     * @throws FactoryException
     */
    public static CoordinateReferenceSystem projAlbersConicEqualAreaCRS(double standard_Parallel_1, double standard_Parallel_2, double central_Meridian) throws FactoryException {
        StringBuilder sb = new StringBuilder();
        sb.append("PROJCS[\"Albers-equalArea\",GEOGCS[\"WGS 84\", DATUM[\"World Geodetic System 1984\", SPHEROID[\"WGS 84\", 6378137.0, 298.257223563, AUTHORITY[\"EPSG\",\"7030\"]], AUTHORITY[\"EPSG\",\"6326\"]], PRIMEM[\"Greenwich\", 0.0, AUTHORITY[\"EPSG\",\"8901\"]], UNIT[\"degree\", 0.017453292519943295], AXIS[\"Geodetic latitude\", NORTH], AXIS[\"Geodetic longitude\", EAST], AUTHORITY[\"EPSG\",\"4326\"]],PROJECTION[\"Albers\"],PARAMETER[\"Standard_Parallel_1\",")
                .append(standard_Parallel_1)
                .append("],PARAMETER[\"Standard_Parallel_2\",")
                .append(standard_Parallel_2)
                .append("],PARAMETER[\"Latitude_Of_Origin\",0],PARAMETER[\"Central_Meridian\",")
                .append(central_Meridian)
                .append("],PARAMETER[\"False_Easting\",0],PARAMETER[\"False_Northing\",0],UNIT[\"m\",1],AXIS[\"Easting\",EAST],AXIS[\"Northing\",NORTH]]\n");
        return CRS.parseWKT(sb.toString());
    }

}
