package com.zb.kl.kldtskeleton.resource;

import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import com.zb.kl.kldtskeleton.utils.geom.*;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.operation.TransformException;

@KLResources(name = "GeoLineStringServices", description = "GeoLineString system services")
public class GeoLineStringServices extends ResourceModel {

    /**
     * 计算多段线长度。
     *
     * @param linestring 几何对象
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "length", name = "length", description = "计算多段线长度")
    @KLServiceResult(code = "result", name = "result", description = "计算多段线长度", dataType = "DOUBLE")
    public double length(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring
    ) throws ParseException {

        return GeoLineString.length(GeoUtils.createLineByWKT(linestring));
    }

    /**
     * 判断一个线性几何对象是否是一个闭合且简单的环（Ring）。
     * 一个环是指一个闭合的线性几何对象，并且没有自交点。
     * 这个函数常用于验证多边形的边界是否符合环的条件。
     *
     * @param linestring 几何对象
     * @return 返回值示例：true
     */
    @KLServiceDefinition(code = "isRing", name = "isRing", description = "判断一个线性几何对象是否是一个闭合且简单的环")
    @KLServiceResult(code = "result", name = "result", description = "判断一个线性几何对象是否是一个闭合且简单的环", dataType = "BOOLEAN")
    public boolean isRing(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring
    ) throws ParseException {

        return GeoLineString.isRing(GeoUtils.createLineByWKT(linestring));
    }

    /**
     * 计算多段线上顶点的数量。
     *
     * @param linestring 几何对象
     * @return 返回值示例：true
     */
    @KLServiceDefinition(code = "numPoints", name = "numPoints", description = "计算多段线上顶点的数量")
    @KLServiceResult(code = "result", name = "result", description = "计算多段线上顶点的数量", dataType = "INT")
    public int numPoints(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring
    ) throws ParseException {

        return GeoLineString.numPoints(GeoUtils.createLineByWKT(linestring));
    }

    /**
     * 计算多段线在等距投影下的距离长度，计算的结果单位为米。
     *
     * @param linestring 几何对象
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "equidistantProjLength", name = "equidistantProjLength", description = "计算多段线在等距投影下的距离长度")
    @KLServiceResult(code = "result", name = "result", description = "计算多段线在等距投影下的距离长度", dataType = "DOUBLE")
    public double equidistantProjLength(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring
    ) throws ParseException, FactoryException, TransformException {

        return GeoLineString.equidistantProjLength(GeoUtils.createLineByWKT(linestring));
    }


    /**
     * 线要素起始点坐标。
     *
     * @param linestring 几何对象
     * @return 返回值示例：point(123,24)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Point类型
     */
    @KLServiceDefinition(code = "startPoint", name = "startPoint", description = "线要素起始点坐标")
    @KLServiceResult(code = "result", name = "result", description = "线要素起始点坐标", dataType = "POINT")
    public String startPoint(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring
    ) throws ParseException {
        Point p = GeoLineString.startPoint(GeoUtils.createLineByWKT(linestring));
        return GeometryUtil.geomToWkt(p);
    }

    /**
     * 线要素最后一个点坐标。
     *
     * @param linestring 几何对象
     * @return 返回值示例：point(123,24)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Point类型
     */
    @KLServiceDefinition(code = "endPoint", name = "endPoint", description = "线要素最后一个点坐标")
    @KLServiceResult(code = "result", name = "result", description = "线要素最后一个点坐标", dataType = "POINT")
    public String endPoint(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring
    ) throws ParseException {
        Point p = GeoLineString.endPoint(GeoUtils.createLineByWKT(linestring));
        return GeometryUtil.geomToWkt(p);
    }

    /**
     * 计算多段线上第 N 个点的坐标。
     *
     * @param linestring 几何对象
     * @param pointN     点索引
     * @return 返回值示例：point(123,24)
     */
    @KLServiceDefinition(code = "pointN", name = "pointN", description = "计算多段线上第 N 个点的坐标")
    @KLServiceResult(code = "result", name = "result", description = "计算多段线上第 N 个点的坐标", dataType = "POINT")
    public String pointN(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring,
            @KLServiceParameter(code = "pointN", name = "pointN", description = "点索引", dataType = "STRING") final int pointN
    ) throws ParseException {
        Point p = GeoLineString.pointN(GeoUtils.createLineByWKT(linestring), pointN);
        return GeometryUtil.geomToWkt(p);
    }

    /**
     * 计算从多段线起点起 length 长度的点位。
     *
     * @param linestring 几何对象
     * @param length     线段长度
     * @return 返回值示例：point(123,24)
     */
    @KLServiceDefinition(code = "lengthOnLineString", name = "lengthOnLineString", description = "计算从多段线起点起 length 长度的点位坐标")
    @KLServiceResult(code = "result", name = "result", description = "计算从多段线起点起 length 长度的点位坐标", dataType = "POINT")
    public String lengthOnLineString(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring,
            @KLServiceParameter(code = "length", name = "length", description = "线段长度", dataType = "DOUBLE") final double length
    ) throws ParseException, FactoryException, TransformException {
        Point p = GeoLineString.lengthOnLineString(GeoUtils.createLineByWKT(linestring), length);
        return GeometryUtil.geomToWkt(p);
    }

    /**
     * 将多段线顶点顺序进行翻转得到新的多段线
     *
     * @param linestring 几何对象
     * @return 返回值示例：LineString(123 24, 125 26)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或LineString类型
     */
    @KLServiceDefinition(code = "reverse", name = "reverse", description = "多段线顶点顺序进行翻转得到新的多段线")
    @KLServiceResult(code = "result", name = "result", description = "多段线顶点顺序进行翻转得到新的多段线", dataType = "LINESTRING")
    public String reverse(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring
    ) throws ParseException {
        LineString ls = GeoLineString.reverse(GeoUtils.createLineByWKT(linestring));
        return GeometryUtil.geomToWkt(ls);
    }

    /**
     * 计算两点之间的子线段。
     *
     * @param linestring 几何对象
     * @param startPoint 起始点坐标
     * @param endPoint   终点坐标
     * @return 返回值示例：LineString(123 24, 125 26)
     */
    @KLServiceDefinition(code = "extractLine", name = "extractLine", description = "计算两点之间的子线段")
    @KLServiceResult(code = "result", name = "result", description = "计算两点之间的子线段", dataType = "GEOMETRY")
    public String extractLine(
            @KLServiceParameter(code = "linestring", name = "linestring", description = "几何数据如：LINESTRING(0 0, 2 0)", dataType = "STRING") final String linestring,
            @KLServiceParameter(code = "startPoint", name = "startPoint", description = "起始点坐标", dataType = "STRING") final String startPoint,
            @KLServiceParameter(code = "endPoint", name = "endPoint", description = "终点坐标", dataType = "STRING") final String endPoint
    ) throws ParseException {
        Geometry geometry = GeoLineString.extractLine(
                GeoUtils.createLineByWKT(linestring),
                GeoUtils.createCoordinateByWKT(startPoint),
                GeoUtils.createCoordinateByWKT(endPoint
                ));
        return GeometryUtil.geomToWkt(geometry);
    }

}
