package com.zb.kl.kldtskeleton.resource;

import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicLineString;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import com.zb.kl.kldtskeleton.utils.geom.GeoModel;
import com.zb.kl.kldtskeleton.utils.geom.GeoUtils;
import com.zb.kl.kldtskeleton.utils.geom.GeometryUtil;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.ParseException;

@Slf4j
@KLResources(name = "GeometryServices", description = "Geometry system services")
public class GeometryServices extends ResourceModel {

    /**
     * 几何对象的维度
     * 用于获取一个几何对象的拓扑维度。这个方法返回一个整数值，指示几何对象的维度。维度可以是 0、1 或 2，分别对应于点（Point）、线（LineString）和面（Polygon）。
     * 对于多点（MultiPoint）、多线（MultiLineString）或多面（MultiPolygon）等复合几何对象，返回的维度通常是构成该复合几何对象的最大维度。
     * 例如一个多点对象的维度仍然是0，因为点的最大维度是0；一个多线对象的维度是1；一个多面对象的维度是2。
     *
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * 0：点（Point），表示一个位置。
     * 1：线（LineString），表示一系列相连的线段。
     * 2：面（Polygon），表示一个闭合的多边形。
     */
    @KLServiceDefinition(code = "dimension", name = "dimension", description = "几何对象的维度")
    @KLServiceResult(code = "result", name = "result", description = "几何对象的维度", dataType = "INT")
    public int dimension(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POINT (20.013388 30.715519)", dataType = "STRING") final String geom
    ) throws ParseException {

        return GeoModel.dimension(GeoUtils.createGeometryByWKT(geom));
    }

    /**
     * 几何对象的类型：
     * 常见的几何类型包括：
     * POINT: 点；
     * LINESTRING: 线；
     * POLYGON: 多边形；
     * MULTIPOINT: 多点；
     * MULTILINESTRING: 多线；
     * MULTIPOLYGON: 多多边形；
     *
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * POINT: 点；
     * LINESTRING: 线；
     * POLYGON: 多边形；
     * MULTIPOINT: 多点；
     * MULTILINESTRING: 多线；
     * MULTIPOLYGON: 多多边形；
     */
    @KLServiceDefinition(code = "geometryType", name = "geometryType", description = "几何对象的类型")
    @KLServiceResult(code = "result", name = "result", description = "几何对象的类型", dataType = "INT")
    public String geometryType(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POINT (20.013388 30.715519)", dataType = "STRING") final String geom
    ) throws ParseException {

        return GeoModel.geometryType(GeoUtils.createGeometryByWKT(geom));
    }


    /**
     * 几何对象所使用的坐标系统：
     * 用于标识几何对象所使用的坐标系。SRID 帮助你在处理空间数据时确保坐标系的一致性和准确性。
     * 一些常见的 SRID 包括：
     * 4326: WGS 84 坐标系（常用在 GPS 数据中）。
     * 3857: Web Mercator 坐标系（常用在 Web 地图应用中）。
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * 4326: WGS 84 坐标系（常用在 GPS 数据中）。
     * 3857: Web Mercator 坐标系（常用在 Web 地图应用中）。
     */
    @KLServiceDefinition(code = "getSRID", name = "getSRID", description = "几何对象所使用的坐标系统")
    @KLServiceResult(code = "result", name = "result", description = "几何对象所使用的坐标系统", dataType = "INT")
    public int getSRID(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom
    ) throws ParseException {

        return GeoModel.SRID(GeoUtils.createGeometryByWKT(geom));
    }

    /**
     * 几何对象的文本表达：
     * 将几何对象转换为文本形式（WKT，Well-Known Text）表示。这种表示方式便于查看和理解几何对象的具体结构
     * @param geom
     * @return
     * 返回值示例：
     * POLYGON((123.45 34.56,123.47 34.58,123.47 34.56,123.45 34.56))
     */
    @KLServiceDefinition(code = "asText", name = "asText", description = "几何对象的文本表达")
    @KLServiceResult(code = "result", name = "result", description = "几何对象的文本表达", dataType = "STRING")
    public String asText(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom
    ) throws ParseException {

        return GeoModel.asText(GeoUtils.createGeometryByWKT(geom));
    }

    /**
     * 检查几何对象的几何字段是否为空，如果几何对象为空，则返回 true；否则返回 false。
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "isEmpty", name = "isEmpty", description = "检查几何对象的几何字段是否为空")
    @KLServiceResult(code = "result", name = "result", description = "检查几何对象的几何字段是否为空", dataType = "BOOLEAN")
    public boolean isEmpty(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom
    ) throws ParseException {

        return GeoModel.isEmpty(GeoUtils.createGeometryByWKT(geom));
    }

    /**
     * 检查一个几何对象是否简单（simple）。
     * 简单几何对象是指没有自相交或自重叠的几何对象。
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "isSimple", name = "isSimple", description = "检查一个几何对象是否简单")
    @KLServiceResult(code = "result", name = "result", description = "检查一个几何对象是否简单", dataType = "BOOLEAN")
    public boolean isSimple(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom
    ) throws ParseException {

        return GeoModel.isSimple(GeoUtils.createGeometryByWKT(geom));
    }

    /**
     * 用于比较两个几何对象是否完全相等。
     * 这意味着两个几何对象在几何结构和坐标上完全相同。（
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "equals", name = "equals", description = "比较两个几何对象是否完全相等")
    @KLServiceResult(code = "result", name = "result", description = "比较两个几何对象是否完全相等", dataType = "BOOLEAN")
    public boolean equals(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.equals(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }

    /**
     * 用于判断两个几何对象是否不相交（即它们之间没有任何共享的空间）。
     * 如果两个几何对象不相交，则意味着它们之间没有任何重叠的部分。
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "disjoint", name = "disjoint", description = "判断两个几何对象是否不相交")
    @KLServiceResult(code = "result", name = "result", description = "判断两个几何对象是否不相交", dataType = "BOOLEAN")
    public boolean disjoint(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.disjoint(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }

    /**
     * 用于判断两个几何对象是否相交。
     * 如果两个几何对象有至少一个公共点，则认为它们相交
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "intersects", name = "intersects", description = "判断两个几何对象是否相交")
    @KLServiceResult(code = "result", name = "result", description = "判断两个几何对象是否相交", dataType = "BOOLEAN")
    public boolean intersects(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.intersects(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }

    /**
     * 判断两个几何对象是否接触但不相交。
     * 这意味着两个几何对象仅在边界上接触，而不在内部相交
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "touches", name = "touches", description = "判断两个几何对象是否接触但不相交")
    @KLServiceResult(code = "result", name = "result", description = "判断两个几何对象是否接触但不相交", dataType = "BOOLEAN")
    public boolean touches(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.touches(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }

    /**
     * 判断两个几何对象是否交叉。
     * 如果两个几何对象在内部相交但不是完全包含或相等，则认为它们交叉。
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "crosses", name = "crosses", description = "判断两个几何对象是否交叉")
    @KLServiceResult(code = "result", name = "result", description = "判断两个几何对象是否交叉", dataType = "BOOLEAN")
    public boolean crosses(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.crosses(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }

    /**
     * 判断一个几何对象是否完全位于另一个几何对象的内部。
     * 这意味着第一个几何对象的所有点都位于第二个几何对象的内部，并且两个几何对象的边界不重合
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "within", name = "within", description = "判断一个几何对象是否完全位于另一个几何对象的内部")
    @KLServiceResult(code = "result", name = "result", description = "判断一个几何对象是否完全位于另一个几何对象的内部", dataType = "BOOLEAN")
    public boolean within(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.within(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }

    /**
     * 判断一个几何对象是否包含另一个几何对象。
     * 这意味着第二个几何对象的所有点都位于第一个几何对象的内部，并且两个几何对象的边界可以重合。
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "contains", name = "contains", description = "判断一个几何对象是否包含另一个几何对象")
    @KLServiceResult(code = "result", name = "result", description = "判断一个几何对象是否包含另一个几何对象", dataType = "BOOLEAN")
    public boolean contains(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.contains(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }

    /**
     * 判断两个几何对象是否部分重叠。
     * 这意味着两个几何对象在内部有重叠区域，但它们的边界不完全相同，并且它们的内部区域也不完全相同。
     * @param geom 几何对象
     * @return
     * 返回值示例：true
     */
    @KLServiceDefinition(code = "overlaps", name = "overlaps", description = "判断两个几何对象是否部分重叠")
    @KLServiceResult(code = "result", name = "result", description = "判断两个几何对象是否部分重叠", dataType = "BOOLEAN")
    public boolean overlaps(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.overlaps(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }

    /**
     * 用于详细分析两个几何对象的空间关系，
     * 通过一个名为 DE-9IM 模型（Dimensionally Extended 9-Intersection Model）的矩阵来描述两者之间的相互位置关系。
     * 这个矩阵由 9 个字符组成，每个字符描述了两个几何对象的边、内部、外部空间的交集情况。
     * 如 "T********"、"0FT1FF102" 等。
     * DE-9IM 模型中的 9 个字符分别对应以下关系：
     * Interior/Interior Intersection (ii): 第一个几何对象的内部与第二个几何对象的内部是否有交集。
     * Interior/Boundary Intersection (ib): 第一个几何对象的内部与第二个几何对象的边界是否有交集。
     * Interior/Exterior Intersection (ie): 第一个几何对象的内部与第二个几何对象的外部是否有交集。
     * Boundary/Interior Intersection (bi): 第一个几何对象的边界与第二个几何对象的内部是否有交集。
     * Boundary/Boundary Intersection (bb): 第一个几何对象的边界与第二个几何对象的边界是否有交集。
     * Boundary/Exterior Intersection (be): 第一个几何对象的边界与第二个几何对象的外部是否有交集。
     * Exterior/Interior Intersection (ei): 第一个几何对象的外部与第二个几何对象的内部是否有交集。
     * Exterior/Boundary Intersection (eb): 第一个几何对象的外部与第二个几何对象的边界是否有交集。
     * Exterior/Exterior Intersection (ee): 第一个几何对象的外部与第二个几何对象的外部是否有交集
     * @param geom 几何对象
     * @return
     * 返回值示例："0FT1FF102"。
     */
    @KLServiceDefinition(code = "relate", name = "relate", description = "详细分析两个几何对象的空间关系")
    @KLServiceResult(code = "result", name = "result", description = "详细分析两个几何对象的空间关系", dataType = "STRING")
    public String relate(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.relate(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }

    /**
     * 用于计算两个几何对象之间的最短距离。
     * 这个函数可以用来测量两点之间的距离，或者两个复杂几何对象（如多边形、线段等）之间的最近距离。
     * @param geom 几何对象
     * @return
     * 返回值示例：1.231
     */
    @KLServiceDefinition(code = "distance", name = "distance", description = "计算两个几何对象之间的最短距离")
    @KLServiceResult(code = "result", name = "result", description = "计算两个几何对象之间的最短距离", dataType = "DOUBLE")
    public double distance(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {

        return GeoModel.distance(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
    }


    /**
     * 几何对象的最小外包矩形：
     * 计算几何对象的最小外包矩形（Minimum Bounding Rectangle, MBR）。这个矩形通常被称为“envelope”，它可以用来快速判断几何对象的大致位置和范围。
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * POLYGON((123.45 34.56,123.47 34.58,123.47 34.56,123.45 34.56))
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Geometry类型
     */
    @KLServiceDefinition(code = "envelope", name = "envelope", description = "几何对象的最小外包矩形")
    @KLServiceResult(code = "result", name = "result", description = "几何对象的最小外包矩形", dataType = "GEOMETRY")
    public String envelope(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom
    ) throws ParseException {
        Geometry geometry = GeoModel.envelope(GeoUtils.createGeometryByWKT(geom));
        return GeometryUtil.geomToWkt(geometry);
    }

    /**
     * 获取一个几何对象的边界。边界是指几何对象的“边缘”部分，具体定义如下：
     * 点（Point）没有边界。
     * 线（LineString）的边界是其端点。
     * 多边形（Polygon）的边界是其外环和内环（如果有）的边界。
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * POLYGON((123.45 34.56,123.47 34.58,123.47 34.56,123.45 34.56))
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Geometry类型
     */
    @KLServiceDefinition(code = "boundary", name = "boundary", description = "获取一个几何对象的边界")
    @KLServiceResult(code = "result", name = "result", description = "获取一个几何对象的边界", dataType = "GEOMETRY")
    public String boundary(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom
    ) throws ParseException {
        Geometry geometry = GeoModel.boundary(GeoUtils.createGeometryByWKT(geom));
        return GeometryUtil.geomToWkt(geometry);
    }

    /**
     * 用于创建一个几何对象周围的缓冲区。
     * 这个缓冲区是指围绕原始几何对象一定距离内的所有点构成的新几何对象。
     * 缓冲区可以用于创建地理实体的邻近区域，例如道路周围的可通行区域或建筑物周围的空地范围。
     * 缓冲区的生成方式包括：
     * quadsegs:控制圆弧的分割精度，默认为8。
     * endcapstyle:控制端点的样式，默认为ROUND
     * joinstyle:控制连接点的样式，默认为ROUND。
     * mitre_limit:控制尖角的最大长度，默认为0.5。
     * @param geom 几何数据
     * @param distance 距离
     * @param quadrantSegments 扇形段
     * @return
     * 返回值示例：
     * POLYGON((123.45 34.56,123.47 34.58,123.47 34.56,123.45 34.56))
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Geometry类型
     */
    @KLServiceDefinition(code = "buffer", name = "buffer", description = "创建一个几何对象周围的缓冲区")
    @KLServiceResult(code = "result", name = "result", description = "创建一个几何对象周围的缓冲区", dataType = "GEOMETRY")
    public String buffer(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "distance", name = "distance", description = "距离", dataType = "DOUBLE") final double distance,
            @KLServiceParameter(code = "quadrantSegments", name = "quadrantSegments", description = "扇形段", dataType = "INT") final int quadrantSegments
    ) throws ParseException {
        Geometry geometry = GeoModel.buffer(GeoUtils.createGeometryByWKT(geom), distance, quadrantSegments);
        return GeometryUtil.geomToWkt(geometry);
    }

    /**
     * 计算一个几何对象的凸包。
     * 凸包是指包含给定几何对象的最小凸多边形。
     * 这个功能常用于地理数据分析和空间规划等领域，帮助确定一组点或几何对象的最小封闭区域
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * POLYGON((123.45 34.56,123.47 34.58,123.47 34.56,123.45 34.56))
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Geometry类型
     */
    @KLServiceDefinition(code = "convexHull", name = "convexHull", description = "计算一个几何对象的凸包")
    @KLServiceResult(code = "result", name = "result", description = "计算一个几何对象的凸包", dataType = "GEOMETRY")
    public String convexHull(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom
    ) throws ParseException {
        Geometry geometry = GeoModel.convexHull(GeoUtils.createGeometryByWKT(geom));
        return GeometryUtil.geomToWkt(geometry);
    }

    /**
     * 计算两个几何对象之间的交集。
     * 这个函数可以用来找出两个几何对象共有的部分，
     * 例如两个多边形的重叠区域或两条线段的交点。
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * POLYGON((123.45 34.56,123.47 34.58,123.47 34.56,123.45 34.56))
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Geometry类型
     */
    @KLServiceDefinition(code = "intersection", name = "intersection", description = "计算一个几何对象的凸包")
    @KLServiceResult(code = "result", name = "result", description = "计算一个几何对象的凸包", dataType = "GEOMETRY")
    public String intersection(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {
        Geometry geometry = GeoModel.intersection(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
        return GeometryUtil.geomToWkt(geometry);
    }

    /**
     * 用于合并多个几何对象，生成一个新的几何对象。
     * 这个函数可以用来组合多个几何对象（如多边形、线段或点）成一个单一的几何对象。
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * POLYGON((123.45 34.56,123.47 34.58,123.47 34.56,123.45 34.56))
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Geometry类型
     */
    @KLServiceDefinition(code = "union", name = "union", description = "用于合并多个几何对象，生成一个新的几何对象")
    @KLServiceResult(code = "result", name = "result", description = "用于合并多个几何对象，生成一个新的几何对象", dataType = "GEOMETRY")
    public String union(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {
        Geometry geometry = GeoModel.union(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
        return GeometryUtil.geomToWkt(geometry);
    }

    /**
     * 用于计算两个几何对象之间的差集。
     * 这个函数可以用来找出第一个几何对象中去掉第二个几何对象后的剩余部分。
     * 差集通常用于从一个几何对象中移除另一个几何对象的覆盖区域。
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * POLYGON((123.45 34.56,123.47 34.58,123.47 34.56,123.45 34.56))
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Geometry类型
     */
    @KLServiceDefinition(code = "difference", name = "difference", description = "计算两个几何对象之间的差集")
    @KLServiceResult(code = "result", name = "result", description = "计算两个几何对象之间的差集", dataType = "GEOMETRY")
    public String difference(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {
        Geometry geometry = GeoModel.difference(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
        return GeometryUtil.geomToWkt(geometry);
    }

    /**
     * 计算两个几何对象之间的对称差集。
     * 对称差集是指两个几何对象中互不重叠的部分。
     * 具体来说，它是第一个几何对象中去掉第二个几何对象的部分以及第二个几何对象中去掉第一个几何对象的部分的并集。
     * @param geom 几何数据
     * @return
     * 返回值示例：
     * POLYGON((123.45 34.56,123.47 34.58,123.47 34.56,123.45 34.56))
     * TODO 待完善,返回值暂时用String类型 返回的是wkt 后续可能会改为GeoJson类型或Geometry类型
     */
    @KLServiceDefinition(code = "symDifference", name = "symDifference", description = "计算两个几何对象之间的对称差集")
    @KLServiceResult(code = "result", name = "result", description = "计算两个几何对象之间的对称差集", dataType = "GEOMETRY")
    public String symDifference(
            @KLServiceParameter(code = "geom", name = "geom", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String geom,
            @KLServiceParameter(code = "other", name = "other", description = "几何数据如：POLYGON((20 10, 30 0, 40 10, 30 20, 20 10))", dataType = "STRING") final String other
    ) throws ParseException {
        Geometry geometry = GeoModel.symDifference(GeoUtils.createGeometryByWKT(geom), GeoUtils.createGeometryByWKT(other));
        return GeometryUtil.geomToWkt(geometry);
    }


    public static void main(String[] args) {

        String string = "1,2;3,4";
        try {
            IBasicType newValue = DataType.convertToPrimitive(string, "LineString");
            System.out.println(newValue.getValue());
            BasicLineString basicPoint = (BasicLineString) newValue;
            System.out.println(basicPoint.getLineString().toString());

            log.info(GeoModel.geometryType(basicPoint.getLineString()));
            log.info("--"+GeoModel.SRID(basicPoint.getLineString()));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

}
