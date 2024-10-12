//package com.zb.kl.kldtskeleton.resource;
//
//import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
//import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
//import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
//import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
//import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
//import com.zb.kl.kldtskeleton.utils.geom.GeoPoint;
//import com.zb.kl.kldtskeleton.utils.geom.GeoUtils;
//import com.zb.kl.kldtskeleton.utils.geom.GeometryUtil;
//import org.locationtech.jts.geom.Point;
//import org.locationtech.jts.io.ParseException;
//import org.opengis.referencing.FactoryException;
//import org.opengis.referencing.operation.TransformException;
//
//@KLResources(name = "GeoMultiPointServices", description = "GeoMultiPoin system services")
//public class GeoMultiPointServices extends ResourceModel {
//
//    /**
//     * 获取点要素的X坐标
//     * @param point 几何对象
//     * @return
//     * 返回值示例：12.342
//     */
//    @KLServiceDefinition(code = "X", name = "X", description = "获取点要素的X坐标")
//    @KLServiceResult(code = "result", name = "result", description = "获取点要素的X坐标", dataType = "DOUBLE")
//    public double X(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519)", dataType = "STRING") final String point
//    ) throws ParseException {
//
//        return GeoPoint.X(GeoUtils.createPointByWKT(point));
//    }
//
//    /**
//     * 获取点要素的Y坐标
//     * @param point 几何对象
//     * @return
//     * 返回值示例：12.342
//     */
//    @KLServiceDefinition(code = "Y", name = "Y", description = "获取点要素的Y坐标")
//    @KLServiceResult(code = "result", name = "result", description = "获取点要素的Y坐标", dataType = "DOUBLE")
//    public double Y(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519)", dataType = "STRING") final String point
//    ) throws ParseException {
//
//        return GeoPoint.Y(GeoUtils.createPointByWKT(point));
//    }
//
//    /**
//     * 获取点要素的Z坐标
//     * @param point 几何对象
//     * @return
//     * 返回值示例：12.342
//     */
//    @KLServiceDefinition(code = "Z", name = "Z", description = "获取点要素的Z坐标")
//    @KLServiceResult(code = "result", name = "result", description = "获取点要素的Z坐标", dataType = "DOUBLE")
//    public double Z(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String point
//    ) throws ParseException {
//
//        return GeoPoint.Z(GeoUtils.createPointByWKT(point));
//    }
//
//    /**
//     * 计算两点之间的距离，
//     * 该距离为经过等距投影后的距离，单位：米。
//     * @param point 几何对象
//     * @param other 几何对象
//     * @return
//     * 返回值示例：12.342
//     */
//    @KLServiceDefinition(code = "distanceMeters", name = "distanceMeters", description = "计算两点之间的距离(等距投影后)")
//    @KLServiceResult(code = "result", name = "result", description = "计算两点之间的距离(等距投影后)", dataType = "DOUBLE")
//    public double distanceMeters(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String point,
//            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String other
//    ) throws ParseException, FactoryException, TransformException {
//
//        return GeoPoint.distanceMeters(GeoUtils.createPointByWKT(point), GeoUtils.createPointByWKT(other));
//    }
//
//    /**
//     * 计算两点之间等角航线距离，单位：米。
//     * @param point 几何对象
//     * @param other 几何对象
//     * @return
//     * 返回值示例：12.342
//     */
//    @KLServiceDefinition(code = "rhumbDistance", name = "rhumbDistance", description = "计算两点之间等角航线距离")
//    @KLServiceResult(code = "result", name = "result", description = "计算两点之间等角航线距离", dataType = "DOUBLE")
//    public double rhumbDistance(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String point,
//            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String other
//    ) throws ParseException {
//
//        return GeoPoint.rhumbDistance(GeoUtils.createPointByWKT(point), GeoUtils.createPointByWKT(other));
//    }
//
//    /**
//     * 计算两点之间大圆航线距离，单位：米。
//     * @param point 几何对象
//     * @param other 几何对象
//     * @return
//     * 返回值示例：12.342
//     */
//    @KLServiceDefinition(code = "greatCircleDistance", name = "greatCircleDistance", description = "计算两点之间大圆航线距离")
//    @KLServiceResult(code = "result", name = "result", description = "计算两点之间大圆航线距离", dataType = "DOUBLE")
//    public double greatCircleDistance(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String point,
//            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String other
//    ) throws ParseException {
//
//        return GeoPoint.greatCircleDistance(GeoUtils.createPointByWKT(point), GeoUtils.createPointByWKT(other));
//    }
//
//    /**
//     * 已知地球上两点，计算从起始点到结束点经大圆航线的起始方位角，单位：度。
//     * @param point 几何对象
//     * @param other 几何对象
//     * @return
//     * 返回值示例：12.342
//     */
//    @KLServiceDefinition(code = "initialBearing", name = "initialBearing", description = "计算从起始点到结束点经大圆航线的起始方位角")
//    @KLServiceResult(code = "result", name = "result", description = "计算从起始点到结束点经大圆航线的起始方位角", dataType = "DOUBLE")
//    public double initialBearing(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String point,
//            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String other
//    ) throws ParseException {
//
//        return GeoPoint.initialBearing(GeoUtils.createPointByWKT(point), GeoUtils.createPointByWKT(other));
//    }
//
//    /**
//     * 已知地球上两点，计算从起始点到结束点经大圆航线的结束方位角，单位：度。
//     * @param point 几何对象
//     * @param other 几何对象
//     * @return
//     * 返回值示例：12.342
//     */
//    @KLServiceDefinition(code = "finalBearing", name = "finalBearing", description = "计算从起始点到结束点经大圆航线的结束方位角")
//    @KLServiceResult(code = "result", name = "result", description = "计算从起始点到结束点经大圆航线的结束方位角", dataType = "DOUBLE")
//    public double finalBearing(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String point,
//            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String other
//    ) throws ParseException {
//
//        return GeoPoint.finalBearing(GeoUtils.createPointByWKT(point), GeoUtils.createPointByWKT(other));
//    }
//
//    /**
//     * 已知地球上两点，计算从起始点到结束点沿等角航线的方位角，单位：度。
//     * @param point 几何对象
//     * @param other 几何对象
//     * @return
//     * 返回值示例：12.342
//     */
//    @KLServiceDefinition(code = "rhumbBearing", name = "rhumbBearing", description = "计算从起始点到结束点沿等角航线的方位角")
//    @KLServiceResult(code = "result", name = "result", description = "计算从起始点到结束点沿等角航线的方位角", dataType = "DOUBLE")
//    public double rhumbBearing(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String point,
//            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String other
//    ) throws ParseException {
//
//        return GeoPoint.rhumbBearing(GeoUtils.createPointByWKT(point), GeoUtils.createPointByWKT(other));
//    }
//
//
//    /**
//     * 已知距离（单位：米）和方位角，计算沿大圆航线上的另一点坐标。
//     * @param point 几何对象
//     * @param distance 距离
//     * @param bearing 方位角
//     * @return
//     * 返回值示例：12.342
//     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Point类型
//     */
//    @KLServiceDefinition(code = "greatCircleDestinationPoint", name = "greatCircleDestinationPoint", description = "计算沿大圆航线上的另一点坐标")
//    @KLServiceResult(code = "result", name = "result", description = "计算沿大圆航线上的另一点坐标", dataType = "POINT")
//    public String greatCircleDestinationPoint(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String point,
//            @KLServiceParameter(code = "distance", name = "distance", description = "距离", dataType = "DOUBLE") final double distance,
//            @KLServiceParameter(code = "bearing", name = "bearing", description = "方位角", dataType = "INT") final int bearing
//    ) throws ParseException {
//        Point p = GeoPoint.greatCircleDestinationPoint(GeoUtils.createPointByWKT(point), distance, bearing);
//        return GeometryUtil.geomToWkt(p);
//    }
//
//    /**
//     * 已知距离（单位：米）和方位角，计算沿等角航线上的另一点坐标。
//     * @param point 几何对象
//     * @param distance 距离
//     * @param bearing 方位角
//     * @return
//     * 返回值示例：12.342
//     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Point类型
//     */
//    @KLServiceDefinition(code = "rhumbDestinationPoint", name = "rhumbDestinationPoint", description = "计算沿等角航线上的另一点坐标")
//    @KLServiceResult(code = "result", name = "result", description = "计算沿等角航线上的另一点坐标", dataType = "POINT")
//    public String rhumbDestinationPoint(
//            @KLServiceParameter(code = "point", name = "point", description = "几何数据如：POINT (20.013388 30.715519 5555)", dataType = "STRING") final String point,
//            @KLServiceParameter(code = "distance", name = "distance", description = "距离", dataType = "DOUBLE") final double distance,
//            @KLServiceParameter(code = "bearing", name = "bearing", description = "方位角", dataType = "INT") final int bearing
//    ) throws ParseException {
//        Point p = GeoPoint.rhumbDestinationPoint(GeoUtils.createPointByWKT(point), distance, bearing);
//        return GeometryUtil.geomToWkt(p);
//    }
//
//}
