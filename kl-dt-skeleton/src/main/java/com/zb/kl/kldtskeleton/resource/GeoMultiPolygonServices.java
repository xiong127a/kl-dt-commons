package com.zb.kl.kldtskeleton.resource;

import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import com.zb.kl.kldtskeleton.utils.geom.GeoMultiPolygon;
import com.zb.kl.kldtskeleton.utils.geom.GeoPolygon;
import com.zb.kl.kldtskeleton.utils.geom.GeoUtils;
import com.zb.kl.kldtskeleton.utils.geom.GeometryUtil;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.ParseException;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.operation.TransformException;

@KLResources(code = "GeoMultiPolygonServices", description = "GeoMultiPolygon system services")
public class GeoMultiPolygonServices extends ResourceModel {

    /**
     * 计算多边形面的面积
     *
     * @param multiPolygon 几何对象
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "area", name = "area", description = "计算多边形面的面积")
    @KLServiceResult(code = "result", name = "result", description = "计算多边形面的面积", dataType = "DOUBLE")
    public double area(
            @KLServiceParameter(code = "multiPolygon", name = "multiPolygon", description = "几何数据如：MULTIPOLYGON(((40 10, 30 0, 40 10, 30 20, 40 10),(30 10, 30 0, 40 10, 30 20, 30 10)))", dataType = "STRING") final String multiPolygon
    ) throws ParseException {

        return GeoMultiPolygon.area(GeoUtils.createMulPolygonByWKT(multiPolygon));
    }

    /**
     * 计算中国范围内面状要素面积，该计算方法采用了等积投影计算方式；单位：平方米。
     *
     * @param multiPolygon 几何对象
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "areaInChina", name = "areaInChina", description = "计算中国范围内面状要素面积")
    @KLServiceResult(code = "result", name = "result", description = "计算中国范围内面状要素面积", dataType = "DOUBLE")
    public double areaInChina(
            @KLServiceParameter(code = "multiPolygon", name = "multiPolygon", description = "几何数据如：MULTIPOLYGON(((40 10, 30 0, 40 10, 30 20, 40 10),(30 10, 30 0, 40 10, 30 20, 30 10)))", dataType = "STRING") final String multiPolygon
    ) throws ParseException, FactoryException, TransformException {

        return GeoMultiPolygon.areaInChina(GeoUtils.createMulPolygonByWKT(multiPolygon));
    }

    /**
     * 计算面状要素面积，该计算方法采用了等积投影计算方式；单位：平方米。
     *
     * @param multiPolygon         几何对象
     * @param standard_Parallel_1  标准平线1
     * @param standard_Parallel_2  标准平线2
     * @param central_Meridian   中心经度
     * @return 返回值示例：12.342
     */
    @KLServiceDefinition(code = "albersConicEqualArea", name = "areaInChina", description = "计算面状要素面积")
    @KLServiceResult(code = "result", name = "result", description = "计算面状要素面积", dataType = "DOUBLE")
    public double albersConicEqualArea(
            @KLServiceParameter(code = "multiPolygon", name = "multiPolygon", description = "几何数据如：MULTIPOLYGON(((40 10, 30 0, 40 10, 30 20, 40 10),(30 10, 30 0, 40 10, 30 20, 30 10)))", dataType = "STRING") final String multiPolygon,
            @KLServiceParameter(code = "standard_Parallel_1", name = "standard_Parallel_1", description = "1", dataType = "DOUBLE") final double standard_Parallel_1,
            @KLServiceParameter(code = "standard_Parallel_2", name = "standard_Parallel_2", description = "2", dataType = "DOUBLE") final double standard_Parallel_2,
            @KLServiceParameter(code = "central_Meridian", name = "central_Meridian", description = "3", dataType = "DOUBLE") final double central_Meridian
    ) throws ParseException, FactoryException, TransformException {

        return GeoMultiPolygon.albersConicEqualArea(GeoUtils.createMulPolygonByWKT(multiPolygon), standard_Parallel_1, standard_Parallel_2, central_Meridian);
    }


    /**
     * 计算几何对象（如多边形、点或线）的中心点（centroid）。
     * 中心点（centroid）通常是该对象的几何中心。
     *
     * @param multiPolygon 几何对象
     * @return 返回值示例：point(123,24)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Point类型
     */
    @KLServiceDefinition(code = "centroid", name = "centroid", description = "计算几何对象（如多边形、点或线）的中心点")
    @KLServiceResult(code = "result", name = "result", description = "计算几何对象（如多边形、点或线）的中心点", dataType = "POINT")
    public String centroid(
            @KLServiceParameter(code = "multiPolygon", name = "multiPolygon", description = "几何数据如：MULTIPOLYGON(((40 10, 30 0, 40 10, 30 20, 40 10),(30 10, 30 0, 40 10, 30 20, 30 10)))", dataType = "STRING") final String multiPolygon
    ) throws ParseException {
        Point p = GeoMultiPolygon.centroid(GeoUtils.createMulPolygonByWKT(multiPolygon));
        return GeometryUtil.geomToWkt(p);
    }

    /**
     * 计算一个几何对象的表面点（surface point），
     * 这个点不一定位于几何对象的几何中心，但保证位于该几何对象的表面上。
     *
     * @param multiPolygon 几何对象
     * @return 返回值示例：point(123,24)
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Point类型
     */
    @KLServiceDefinition(code = "pointOnSurface", name = "pointOnSurface", description = "计算一个几何对象的表面点")
    @KLServiceResult(code = "result", name = "result", description = "计算一个几何对象的表面点", dataType = "POINT")
    public String pointOnSurface(
            @KLServiceParameter(code = "multiPolygon", name = "multiPolygon", description = "几何数据如：MULTIPOLYGON(((40 10, 30 0, 40 10, 30 20, 40 10),(30 10, 30 0, 40 10, 30 20, 30 10)))", dataType = "STRING") final String multiPolygon
    ) throws ParseException {
        Point p = GeoMultiPolygon.pointOnSurface(GeoUtils.createMulPolygonByWKT(multiPolygon));
        return GeometryUtil.geomToWkt(p);
    }

}
