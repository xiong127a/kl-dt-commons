package com.zb.kl.kldtskeleton.join.relation;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.springframework.stereotype.Component;

/**
 * 告警计算，计算目标进入和离开的判断逻辑
 */
@Component
public class WarnContained {
    //几何要素创建类
    private static final GeometryFactory factory = new GeometryFactory();

    public static void main(String[] args) {
        Point point_inner = factory.createPoint(new Coordinate(0, 0));
        Point point_outer = factory.createPoint(new Coordinate(2, 2));

        Coordinate[] coordAry = new Coordinate[5];
        coordAry[0] = new Coordinate(-1, 0);
        coordAry[1] = new Coordinate(1, 0);
        coordAry[2] = new Coordinate(1, 1);
        coordAry[3] = new Coordinate(-1, 1);
        coordAry[4] = new Coordinate(-1, 0);
        Polygon aPolygon = factory.createPolygon(coordAry);

        WarnContained warnContained = new WarnContained();

        boolean contained = warnContained.contained(aPolygon, point_inner);//单位统一即可
        System.out.println(contained);

        boolean noContained = warnContained.contained(aPolygon, point_outer);//单位统一即可
        System.out.println(noContained);
    }

    /**
     * 判断目标点与目标区域的关系
     *
     * @param region 目标区域 单位需要与目标点统一（统一为米或者度）
     * @param destPt 目标点位 单位需要与目标区域统一（统一为米或者度）
     * @return true为目标点位于目标区域内，false表示不在目标区域内
     */
    public boolean contained(Polygon region, Coordinate destPt) {
        return contained(region, factory.createPoint(destPt));
    }

    /**
     * 判断目标点与目标区域的关系
     *
     * @param region 目标区域 单位需要与目标点统一（统一为米或者度）
     * @param destPt 目标点位 单位需要与目标区域统一（统一为米或者度）
     * @return true为目标点位于目标区域内，false表示不在目标区域内
     */
    public boolean contained(Polygon region, Point destPt) {
        return region.intersects(destPt);
    }

}
