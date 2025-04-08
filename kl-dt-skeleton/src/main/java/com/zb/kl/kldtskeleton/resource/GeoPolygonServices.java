package com.zb.kl.kldtskeleton.resource;

import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import com.zb.kl.kldtskeleton.utils.geom.GeoLineString;
import com.zb.kl.kldtskeleton.utils.geom.GeoPolygon;
import com.zb.kl.kldtskeleton.utils.geom.GeoUtils;
import com.zb.kl.kldtskeleton.utils.geom.GeometryUtil;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.operation.TransformException;

@KLResources(code = "GeoPolygonServices", description = "GeoPolygon system services")
public class GeoPolygonServices extends ResourceModel {

    /**
     * 计算多边形面的面积
     *
     * @param polygon 几何对象
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "area", name = "area", description = "计算多边形面的面积")
    @KLServiceResult(code = "result", name = "result", description = "计算多边形面的面积", dataType = "DOUBLE")
    public double area(
            @KLServiceParameter(code = "polygon", name = "polygon", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String polygon
    ) throws ParseException {

        return GeoPolygon.area(GeoUtils.createPolygonByWKT(polygon));
    }

    /**
     * 计算中国范围内面状要素面积，该计算方法采用了等积投影计算方式；单位：平方米。
     *
     * @param polygon 几何对象
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "areaInChina", name = "areaInChina", description = "计算中国范围内面状要素面积")
    @KLServiceResult(code = "result", name = "result", description = "计算中国范围内面状要素面积", dataType = "DOUBLE")
    public double areaInChina(
            @KLServiceParameter(code = "polygon", name = "polygon", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String polygon
    ) throws ParseException, FactoryException, TransformException {

        return GeoPolygon.areaInChina(GeoUtils.createPolygonByWKT(polygon));
    }

    /**
     * 计算面状要素面积，该计算方法采用了等积投影计算方式；单位：平方米。
     *
     * @param polygon 几何对象
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "albersConicEqualArea", name = "areaInChina", description = "计算面状要素面积")
    @KLServiceResult(code = "result", name = "result", description = "计算面状要素面积", dataType = "DOUBLE")
    public double albersConicEqualArea(
            @KLServiceParameter(code = "polygon", name = "polygon", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String polygon,
            @KLServiceParameter(code = "standard_Parallel_1", name = "standard_Parallel_1", description = "1", dataType = "DOUBLE") final double standard_Parallel_1,
            @KLServiceParameter(code = "standard_Parallel_2", name = "standard_Parallel_2", description = "2", dataType = "DOUBLE") final double standard_Parallel_2,
            @KLServiceParameter(code = "central_Meridian", name = "central_Meridian", description = "3", dataType = "DOUBLE") final double central_Meridian
    ) throws ParseException, FactoryException, TransformException {

        return GeoPolygon.albersConicEqualArea(GeoUtils.createPolygonByWKT(polygon), standard_Parallel_1, standard_Parallel_2, central_Meridian);
    }

    /**
     * 计算一个多边形（Polygon）内部环的数量。
     * 一个多边形可以包含一个外部环（外边界）和多个内部环（内边界，通常表示洞或孔）。
     *
     * @param polygon 几何对象
     * @return 返回值示例：1
     */
    @KLServiceDefinition(code = "numInteriorRing", name = "numInteriorRing", description = "计算一个多边形（Polygon）内部环的数量")
    @KLServiceResult(code = "result", name = "result", description = "计算一个多边形（Polygon）内部环的数量", dataType = "INT")
    public int numInteriorRing(
            @KLServiceParameter(code = "polygon", name = "polygon", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String polygon
    ) throws ParseException {

        return GeoPolygon.numInteriorRing(GeoUtils.createPolygonByWKT(polygon));
    }


    /**
     * 计算几何对象（如多边形、点或线）的中心点（centroid）。
     * 中心点（centroid）通常是该对象的几何中心。
     *
     * @param polygon 几何对象
     * @return 返回值示例：point(123,24)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Point类型
     */
    @KLServiceDefinition(code = "centroid", name = "centroid", description = "计算几何对象（如多边形、点或线）的中心点")
    @KLServiceResult(code = "result", name = "result", description = "计算几何对象（如多边形、点或线）的中心点", dataType = "POINT")
    public String centroid(
            @KLServiceParameter(code = "polygon", name = "polygon", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String polygon
    ) throws ParseException {
        Point p = GeoPolygon.centroid(GeoUtils.createPolygonByWKT(polygon));
        return GeometryUtil.geomToWkt(p);
    }

    /**
     * 计算一个几何对象的表面点（surface point），
     * 这个点不一定位于几何对象的几何中心，但保证位于该几何对象的表面上。
     *
     * @param polygon 几何对象
     * @return 返回值示例：point(123,24)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Point类型
     */
    @KLServiceDefinition(code = "pointOnSurface", name = "pointOnSurface", description = "计算一个几何对象的表面点")
    @KLServiceResult(code = "result", name = "result", description = "计算一个几何对象的表面点", dataType = "POINT")
    public String pointOnSurface(
            @KLServiceParameter(code = "polygon", name = "polygon", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String polygon
    ) throws ParseException {
        Point p = GeoPolygon.pointOnSurface(GeoUtils.createPolygonByWKT(polygon));
        return GeometryUtil.geomToWkt(p);
    }

    /**
     * 获取一个多边形（Polygon）的外部环（外边界）。
     * 外部环定义了多边形的外围边界。
     * 对于任何有效的多边形，外部环都是闭合的，并且通常是最外层的边界。
     *
     * @param polygon 几何对象
     * @return 返回值示例：LineString(123 24, 125 26)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或LineString类型
     */
    @KLServiceDefinition(code = "exteriorRing", name = "exteriorRing", description = "获取一个多边形（Polygon）的外部环（外边界）")
    @KLServiceResult(code = "result", name = "result", description = "获取一个多边形（Polygon）的外部环（外边界）", dataType = "LINESTRING")
    public String exteriorRing(
            @KLServiceParameter(code = "polygon", name = "polygon", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String polygon
    ) throws ParseException {
        LineString ls = GeoPolygon.exteriorRing(GeoUtils.createPolygonByWKT(polygon));
        return GeometryUtil.geomToWkt(ls);
    }

    /**
     * 获取一个多边形（Polygon）内部的第 N 个环（即内部环）。
     * 一个多边形可以包含一个外部环（外边界）和多个内部环（内边界，通常表示洞或孔）。
     *
     * @param polygon 几何对象
     * @param N 索引
     * @return 返回值示例：LineString(123 24, 125 26)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或LineString类型
     */
    @KLServiceDefinition(code = "interiorRingN", name = "interiorRingN", description = "获取一个多边形（Polygon）内部的第 N 个环（即内部环）")
    @KLServiceResult(code = "result", name = "result", description = "获取一个多边形（Polygon）内部的第 N 个环（即内部环）", dataType = "LINESTRING")
    public String interiorRingN(
            @KLServiceParameter(code = "polygon", name = "polygon", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String polygon,
            @KLServiceParameter(code = "N", name = "N", description = "索引", dataType = "STRING") final int N
    ) throws ParseException {
        LineString ls = GeoPolygon.interiorRingN(GeoUtils.createPolygonByWKT(polygon), N);
        return GeometryUtil.geomToWkt(ls);
    }

}
