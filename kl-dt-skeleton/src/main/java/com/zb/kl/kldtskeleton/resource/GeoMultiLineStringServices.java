package com.zb.kl.kldtskeleton.resource;

import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import com.zb.kl.kldtskeleton.utils.geom.*;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.operation.TransformException;

@KLResources(name = "GeoMultiLineStringServices", description = "GeoMultiLineString system services")
public class GeoMultiLineStringServices extends ResourceModel {

    /**
     * 判断一个线性几何对象是否闭合（closed）。闭合的线性几何对象指的是首尾相连的线段，例如多边形的边界线（LineString）。
     * @param multiLineString 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "isClose", name = "isClose", description = "判断一个线性几何对象是否闭合")
    @KLServiceResult(code = "result", name = "result", description = "判断一个线性几何对象是否闭合", dataType = "BOOLEAN")
    public boolean isClose(
            @KLServiceParameter(code = "multiLineString", name = "multiLineString", description = "几何数据如：MULTILINESTRING((0 0, 2 0),(1 1,2 2))", dataType = "STRING") final String multiLineString
    ) throws ParseException {

        return GeoMultiLineString.isClose(GeoUtils.createMLineByWKT(multiLineString));
    }

    /**
     * 计算多段线长度。
     *
     * @param multiLineString 几何对象
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "length", name = "length", description = "计算多段线长度")
    @KLServiceResult(code = "result", name = "result", description = "计算多段线长度", dataType = "DOUBLE")
    public double length(
            @KLServiceParameter(code = "multiLineString", name = "multiLineString", description = "几何数据如：MULTILINESTRING((0 0, 2 0),(1 1,2 2))", dataType = "STRING") final String multiLineString
    ) throws ParseException {

        return GeoMultiLineString.length(GeoUtils.createMLineByWKT(multiLineString));
    }

    /**
     * 计算多段线在等距投影下的距离长度，
     * 计算的结果单位为米。
     *
     * @param multiLineString 几何对象
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "equidistantProjLength", name = "equidistantProjLength", description = "计算多段线在等距投影下的距离长度")
    @KLServiceResult(code = "result", name = "result", description = "计算多段线在等距投影下的距离长度", dataType = "DOUBLE")
    public double equidistantProjLength(
            @KLServiceParameter(code = "multiLineString", name = "multiLineString", description = "几何数据如：MULTILINESTRING((0 0, 2 0),(1 1,2 2))", dataType = "STRING") final String multiLineString
    ) throws ParseException, FactoryException, TransformException {

        return GeoMultiLineString.equidistantProjLength(GeoUtils.createMLineByWKT(multiLineString));
    }


    /**
     * 计算从多段线起点起length长度的点位。
     *
     * @param multiLineString 几何对象
     * @param length        线段长度
     * @return 返回值示例：point(123,24)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Point类型
     */
    @KLServiceDefinition(code = "lengthOnLineString", name = "lengthOnLineString", description = "计算从多段线起点起length长度的点位")
    @KLServiceResult(code = "result", name = "result", description = "计算从多段线起点起length长度的点位", dataType = "POINT")
    public String lengthOnLineString(
            @KLServiceParameter(code = "multiLineString", name = "multiLineString", description = "几何数据如：MULTILINESTRING((0 0, 2 0),(1 1,2 2))", dataType = "STRING") final String multiLineString,
            @KLServiceParameter(code = "length", name = "length", description = "线段长度", dataType = "STRING") final double length
    ) throws ParseException, FactoryException, TransformException {
        Point p = GeoMultiLineString.lengthOnLineString(GeoUtils.createMLineByWKT(multiLineString), length);
        return GeometryUtil.geomToWkt(p);
    }

    /**
     * 计算两点之间的子线段。
     *
     * @param multiLineString 几何对象
     * @param startPoint 起始点坐标
     * @param endPoint   终点坐标
     * @return 返回值示例：LineString(123 24, 125 26)
     */
    @KLServiceDefinition(code = "extractLine", name = "extractLine", description = "计算两点之间的子线段")
    @KLServiceResult(code = "result", name = "result", description = "计算两点之间的子线段", dataType = "GEOMETRY")
    public String extractLine(
            @KLServiceParameter(code = "multiLineString", name = "multiLineString", description = "几何数据如：MULTILINESTRING((0 0, 2 0),(1 1,2 2))", dataType = "STRING") final String multiLineString,
            @KLServiceParameter(code = "startPoint", name = "startPoint", description = "起始点坐标", dataType = "STRING") final String startPoint,
            @KLServiceParameter(code = "endPoint", name = "endPoint", description = "终点坐标", dataType = "STRING") final String endPoint
    ) throws ParseException {
        Geometry geometry = GeoMultiLineString.extractLine(
                GeoUtils.createMLineByWKT(multiLineString),
                GeoUtils.createCoordinateByWKT(startPoint),
                GeoUtils.createCoordinateByWKT(endPoint
                ));
        return GeometryUtil.geomToWkt(geometry);
    }

}
