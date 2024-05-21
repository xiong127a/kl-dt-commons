package com.zb.kl.kldtcommons.join.trj;

import com.zb.kl.kldtcommons.utils.geom.GeoUtil;
import org.locationtech.jts.algorithm.Length;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.geom.impl.CoordinateArraySequence;
import org.locationtech.jts.linearref.LengthIndexedLine;
import org.locationtech.jts.linearref.LengthLocationMap;
import org.locationtech.jts.linearref.LinearLocation;
import org.locationtech.jts.linearref.LocationIndexedLine;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.operation.TransformException;

import java.time.*;
import java.util.*;

/**
 * 接近计算：已知两个运动目标，以及其中一个运动目标的轨迹，计算另一个运动目标与其在轨迹上的会合位置以及时间点.实现方法为: joinedLocationTime和buildJoinedRegion
 * 使用方法可见main方法中测试代码逻辑.
 */
public class JoinedTraj {

    /**
     * 已知两个运动目标，以及其中一个运动目标的轨迹，计算另一个运动目标与其在轨迹上的会合位置以及时间点.
     *
     * @param aCoordinateTime 敌运动初始位置和时间 坐标单位: 米, 时间单位: 秒
     * @param aSpeed          敌运动速度，单位：米/秒
     * @param aTraj           敌运动预测轨迹 坐标单位：米
     * @param bCoordinateTime 友运动初始位置和时间 坐标单位: 米, 时间单位: 秒
     * @param bSpeed          友运动速度，单位：米/秒
     * @param stepSize        目标模拟计算移动步长，单位：米
     * @param joinedRadius    目标会合判定标准，单位：米
     * @return 返回接近点和接近时间，如果返回null，则表示无法在轨迹附近相遇。如果要获取接近范围，则以此接近点为半径，以joinedRadius半径的缓冲区即为接近范围。
     */
    @Deprecated
    public CoordinateTime joinedLocationTime(CoordinateTime aCoordinateTime, double aSpeed, LineString aTraj, CoordinateTime bCoordinateTime, double bSpeed, double stepSize, double joinedRadius) {
        return joinedLocationTime(aCoordinateTime.getCoord(), aCoordinateTime.getTime(), aSpeed, aTraj, bCoordinateTime.getCoord(), bCoordinateTime.getTime(), bSpeed, stepSize, joinedRadius);
    }

    /**
     * 已知两个运动目标，以及其中一个运动目标的轨迹，计算另一个运动目标与其在轨迹上的会合位置以及时间点.
     * 计算思路：
     * 1.根据敌机出发时间，计算预测轨迹上指定距离的位置和到达时间
     * 2.遍历步骤一中的位置和时间，通过友机的出发时间和速度计算按照步骤一中的时间飞行半径，通过友机的飞行半径和敌机的位置以及接敌半径判断是否相遇(接敌)
     * 3.如果返回值为null，则表示无法在轨迹附近相遇。如果要获取接近范围，则以此接近点为半径，以joinedRadius半径的缓冲区即为接近范围。如果正常返回非空对象，则为接敌点和接敌时间
     *
     * @param aStartPt     敌运动初始位置 坐标单位：米
     * @param aTimeStamp   敌运动初始时间点 单位：秒
     * @param aSpeed       敌运动速度，单位：米/秒
     * @param aTraj        敌运动预测轨迹（二维轨迹） 坐标单位：米
     * @param bStartPt     友运动初始位置 坐标单位：米
     * @param bTimeStamp   友运动初始时间点  单位：秒
     * @param bSpeed       友运动速度 单位：米/秒
     * @param stepSize     目标模拟计算移动步长 单位：米
     * @param joinedRadius 目标会合判定标准 单位：米
     * @return 返回接近点和接近时间，如果返回null，则表示无法在轨迹附近相遇。如果要获取接近范围，则以此接近点为半径，以joinedRadius半径的缓冲区即为接近范围。
     */
    @Deprecated
    public CoordinateTime joinedLocationTime(Coordinate aStartPt, long aTimeStamp, double aSpeed, LineString aTraj, Coordinate bStartPt, long bTimeStamp, double bSpeed, double stepSize, double joinedRadius) {
        CoordinateTime[] coordinateTimes = slitPointOnline(aStartPt, aTimeStamp, aSpeed, aTraj, stepSize);
        int length = coordinateTimes.length;
        for (int i = 0; i < length; i++) {
            CoordinateTime coordinateTime = coordinateTimes[i];
            if (coordinateTime.getTime() <= bTimeStamp) continue;//我方战机还未出发
            if (checkJoining(coordinateTime, new CoordinateTime(bStartPt, bTimeStamp), bSpeed, stepSize)) {//如果相遇
                //System.out.println(ProjTools.projEquidistantRervtGeometry(buildCircle(new CoordinateTime(bStartPt, bTimeStamp).getCoord().getX(), new CoordinateTime(bStartPt, bTimeStamp).getCoord().getY(), (coordinateTime.getTime()-new CoordinateTime(bStartPt, bTimeStamp).getTime())*bSpeed)).toText());
                //System.out.println(ProjTools.projEquidistantRervtGeometry(buildCircle(coordinateTime.getCoord().getX(), coordinateTime.getCoord().getY(), joinedRadius)).toText());
                return coordinateTime;
            }
        }
        return null;
    }

    /**
     * 已知接敌点和接敌缓冲大小计算接敌范围，该范围为一缓冲区
     *
     * @param joinedLocation 坐标单位：米
     * @param joinedRadius   接敌缓冲大小 单位：米
     * @return 接敌区域，单位：度
     */
    public Polygon buildJoinedRegion(Coordinate joinedLocation, double joinedRadius) throws FactoryException, TransformException {
        return (Polygon) ProjTools.projEquidistantRervtGeometry(buildCircle(joinedLocation.getX(), joinedLocation.getY(), joinedRadius));//还原单位为度
    }

    /**
     * 检测是否相遇
     *
     * @param aCoordinateTime 坐标单位：米
     * @param bCoordinateTime 坐标单位：米
     * @param bSpeed          单位：米/秒
     * @param stepSize        单位：米
     * @return
     */
    @Deprecated
    private boolean checkJoining(CoordinateTime aCoordinateTime, CoordinateTime bCoordinateTime, double bSpeed, double stepSize) {
        Geometry aCircle = buildCircle(aCoordinateTime.getCoord().getX(), aCoordinateTime.getCoord().getY(), stepSize);//敌机
        Geometry bCircle = buildCircle(bCoordinateTime.getCoord().getX(), bCoordinateTime.getCoord().getY(), (aCoordinateTime.getTime() - bCoordinateTime.getTime()) * bSpeed);//我方武器
        return aCircle.intersects(bCircle);
    }

    /**
     * 已知线上的一个点和起始时间，计算从该点开始以指定速度沿该线飞行固定距离的点的时间和坐标集
     *
     * @param aStartPt     线上的一个起始点  单位：米
     * @param aTimeStamp   飞行起始时间戳 单位：秒
     * @param aSpeed       飞行速度 单位：米/秒
     * @param aTraj        飞行轨迹  单位：米
     * @param joinedRadius 每隔飞行距离  单位：米
     * @return 返回轨迹上的时序点集合
     */
    @Deprecated
    private CoordinateTime[] slitPointOnline(Coordinate aStartPt, long aTimeStamp, double aSpeed, LineString aTraj, double joinedRadius) {
        LineString subline = (LineString) splitLine(aTraj, aStartPt, aTraj.getEndPoint().getCoordinate());
        LocationIndexedLine locationIndexedLine = new LocationIndexedLine(subline);
        double length = subline.getLength();
        int splitNum = Double.valueOf(Math.ceil(length / joinedRadius)).intValue();
        CoordinateTime[] ret = new CoordinateTime[splitNum];
        double initLength = joinedRadius / 2;
        for (int i = 0; i < splitNum; i++) {
            Coordinate result = locationIndexedLine.extractPoint(LengthLocationMap.getLocation(subline, initLength));
            ret[i] = new CoordinateTime(result, aTimeStamp + Double.valueOf(initLength / aSpeed).longValue());
            initLength = initLength + joinedRadius;
        }
        return ret;
    }

    /**
     * 计算轨迹子线段
     *
     * @param traj    坐标单位：米
     * @param startPt 坐标单位：米
     * @param endPt   坐标单位：米
     * @return 轨迹子线段几何图形
     */
    private Geometry splitLine(LineString traj, Coordinate startPt, Coordinate endPt) {
        LocationIndexedLine lil = new LocationIndexedLine(traj);
        LinearLocation start = lil.indexOf(startPt);
        LinearLocation end = lil.indexOf(endPt);
        return lil.extractLine(start, end);
    }

    /**
     * 已知圆心和半径生成圆形
     *
     * @param centerX 单位：米
     * @param centerY 单位：米
     * @param radius  单位：米
     * @return 圆几何图形
     */
    private Geometry buildCircle(double centerX, double centerY, double radius) {
        GeometryFactory factory = new GeometryFactory();
        int numSides = 32;
        Coordinate[] coordinates = new Coordinate[numSides + 1];
        for (int i = 0; i < numSides; i++) {
            double angle = 2 * Math.PI * i / numSides;
            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);
            coordinates[i] = new Coordinate(x, y);
        }
        coordinates[numSides] = coordinates[0];//多边形闭合
        return factory.createPolygon(factory.createLinearRing(coordinates), null);
    }

    /**
     * 时间戳计算，例如：想要计算 "2024-04-23 14:30:30"的时间戳，对应的参数列表为 year = 2024;month = 4;day = 23;hour = 14;minute = 30;second = 30;
     *
     * @param year       年
     * @param month      月
     * @param dayOfMonth 日
     * @param hour       时
     * @param minute     分
     * @param second     秒
     * @return 返回秒单位的时间戳
     */
    public long getTimestamp(int year, int month, int dayOfMonth, int hour, int minute, int second) {
        LocalDateTime dateTime = LocalDateTime.of(year, month, dayOfMonth, hour, minute, second);
        ZoneId beijingTimeZone = ZoneId.of("Asia/Shanghai"); // 使用 Asia/Shanghai 代表中国标准时间（北京时）
        Instant instant = dateTime.atZone(beijingTimeZone).toInstant();
        return instant.toEpochMilli() / 1000;//毫秒转秒
    }

    /**
     * 通过北京时时间戳计算时间
     *
     * @param secondTimestampOfBeijingTime 单位：秒
     * @return 时间
     */
    public LocalDateTime getTime(long secondTimestampOfBeijingTime) {
        Instant instant = Instant.ofEpochMilli(secondTimestampOfBeijingTime * 1000);
        return instant.atZone(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
    }

    /**
     * @param coords       预测的轨迹点 包含（经纬度，高度，时间戳，等其他属性信息）
     * @param bStartPt     我方飞行器出发位置点 单位：经纬度
     * @param bTimeStamp   我方飞行器出发时间 单位：秒级时间戳
     * @param bSpeed       我方飞行器出发速度  单位：米/秒
     * @param stepSize     计算时在预测轨迹上采样的间隔距离 单位：米
     * @param joinedRadius 接敌距离阈值 单位：米
     * @return 返回值类型Map, 包含三个字段：time:接敌时间（单位：秒级时间戳）,region:接敌区域（单位：经纬度），hei:接敌高度（单位：米）
     */
    public Map<String, String> joinedLocationTime(Trajectory[] coords, Coordinate bStartPt, long bTimeStamp, double bSpeed, double stepSize, double joinedRadius) throws FactoryException, TransformException {
        Map<String, String> ret = new HashMap();
        Trajectory[] stepCoords = resamplePts(coords, stepSize, false);

        //Trajectory[] stepCoords1 = resamplePts(coords, stepSize, true);
        //System.out.println("采样数据：" + lonlatLineString(stepCoords1).toText());

        Coordinate bStartPt_plane = planePoint(bStartPt);
        int length = stepCoords.length;
        for (int i = 0; i < length; i++) {
            Trajectory stepCoord = stepCoords[i];
            long time = stepCoord.getTime();
            if (time < bTimeStamp) {//此时我方拦截机未起飞
                continue;
            }
            double bFlydis = (time - bTimeStamp) * bSpeed;//按照当前敌机采样时间计算我方战机飞行的距离
            if (checkJoining(stepCoord.getX(), stepCoord.getY(), joinedRadius, bStartPt_plane.getX(), bStartPt_plane.getY(), bFlydis)) {
                ret.put("time", String.valueOf(time));//接敌时间
                Geometry joinedRegion = buildJoinedRegion(new Coordinate(stepCoord.getX(), stepCoord.getY()), joinedRadius);//输出经纬度格式范围
                ret.put("region", joinedRegion.toText());//接敌区域
                ret.put("hei", String.valueOf(stepCoord.getAlt()));//接敌高度
                break;
            }
        }
        return ret;
    }

    private boolean checkJoining(double ax, double ay, double joinedRadius, double bx, double by, double bdis) {
        Geometry aCircle = buildCircle(ax, ay, joinedRadius);//敌机
        Geometry bCircle = buildCircle(bx, by, bdis);//我方武器
        return aCircle.intersects(bCircle);
    }

    /**
     * 轨迹采样,已知四维轨迹点位（经度，纬度，高度，时间）根据距离进行采样,采样后的数据中保留原轨迹点数据
     *
     * @param coords            基准轨迹数据 坐标单位：经纬度
     * @param distanceThreshold 采样距离 长度单位：米
     * @return 采样后的轨迹点 坐标单位：经纬度
     */
    public Trajectory[] resamplePts(Trajectory[] coords, double distanceThreshold, boolean retLonLat) throws FactoryException, TransformException {
        LineString ls2D = planeLineString(coords);//经纬度转换平面坐标
        List<Trajectory> retAry = new ArrayList<>();
        //按照距离进行二维采样，然后再线性转换成三维数据
        LocationIndexedLine locationIndexedLine = new LocationIndexedLine(ls2D);
        int length = coords.length;
        int preKeyIndex = 0;//初始化时关键点位key
        double initResLength = 0;//初始化采样距离
        Trajectory firstTrajPt = new Trajectory(ls2D.getCoordinateN(0).getX(), ls2D.getCoordinateN(0).getY(), coords[0].getTime(), coords[0].getAlt());
        retAry.add(firstTrajPt);
        for (int i = 1; i < length; i++) {
            double dis = disBetween2Pt(ls2D.getCoordinateN(preKeyIndex), ls2D.getCoordinateN(i));
            double curResLengthTmp = initResLength;
            if (dis > distanceThreshold) {//需进行采样
                while (curResLengthTmp < initResLength + dis) {
                    curResLengthTmp = curResLengthTmp + distanceThreshold;
                    double fraction = (curResLengthTmp - initResLength) / dis;
                    Trajectory preKeyPt = coords[preKeyIndex];
                    Trajectory nextKeyPt = coords[i];
                    long time = preKeyPt.getTime() + Double.valueOf(fraction * (nextKeyPt.getTime() - preKeyPt.getTime())).longValue();//线性采样时间
                    double alt = preKeyPt.getAlt() + fraction * (nextKeyPt.getAlt() - preKeyPt.getAlt());//线性采样高度

                    Coordinate tmpResPt = locationIndexedLine.extractPoint(LengthLocationMap.getLocation(ls2D, curResLengthTmp));//等距采样坐标
                    retAry.add(new Trajectory(tmpResPt.getX(), tmpResPt.getY(), time, alt));
                }
                retAry.remove(retAry.size() - 1);//最后一个点需要删除，因为采样的最后一个点时的长度已经大于了开始到下一个关键点的长度，此时需要添加的点应该为关键点的坐标
            }
            Coordinate keyCoordinate = ls2D.getCoordinateN(i);
            retAry.add(new Trajectory(keyCoordinate.getX(), keyCoordinate.getY(), coords[i].getTime(), coords[i].getAlt()));
            initResLength = initResLength + dis;
            preKeyIndex++;
        }
        Trajectory[] ret = retAry.toArray(new Trajectory[retAry.size()]);
        if (retLonLat) {
            convertLonLat(ret);//平面坐标转换经纬度
        }
        return ret;
    }

    /**
     * 给定一个轨迹序列数组（经纬度，高度，时间），从任意时间区间内（timeStart-timeEnd）采样（ptNum）个经纬度点。
     *
     * @param coords
     * @param timeStart
     * @param timeEnd
     * @param ptNum
     * @return
     */
    public Trajectory[] resamplePts(Trajectory[] coords, long timeStart, long timeEnd, int ptNum) throws FactoryException, TransformException {
        Trajectory[] pts = getPts(coords, timeStart, timeEnd);
        return resamplePts(pts, timeEnd, ptNum);
    }

    /**
     * 搜索时间段包含timeStart-timeEnd的轨迹点关键点集合
     *
     * @param coords
     * @param timeStart
     * @param timeEnd
     * @return
     */
    private Trajectory[] getPts(Trajectory[] coords, long timeStart, long timeEnd) throws FactoryException, TransformException {
        List<Trajectory> retLst = new ArrayList<>();
        int insertionPosition = findInsertionPosition(coords, timeStart);
        for (int i = insertionPosition; i < coords.length; i++) {
            long time = coords[i].getTime();
            retLst.add(coords[i]);
            if (time >= timeEnd) {
                break;
            }
        }
        double fraction = (timeStart - coords[insertionPosition].getTime()) * 1.0 / (coords[insertionPosition + 1].getTime() - coords[insertionPosition].getTime());
        retLst.set(0, getFractionTraj(coords[insertionPosition], coords[insertionPosition + 1], fraction));
        return retLst.toArray(new Trajectory[retLst.size()]);
    }

    /**
     * @param trajStart 起始轨迹点：经纬度
     * @param trajEnd   结束轨迹点：经纬度
     * @param fraction  指定的比例
     * @return
     */
    private Trajectory getFractionTraj(Trajectory trajStart, Trajectory trajEnd, double fraction) throws FactoryException, TransformException {
        Trajectory[] trajAry = {trajStart, trajEnd};
        LineString lineString = planeLineString(trajAry);
        LocationIndexedLine locationIndexedLine = new LocationIndexedLine(lineString);
        Coordinate tmpResPt = locationIndexedLine.extractPoint(LengthLocationMap.getLocation(lineString, lineString.getLength() * fraction));//等距采样坐标
        double hei = trajStart.getAlt() + fraction * (trajEnd.getAlt() - trajStart.getAlt());
        long time = trajStart.getTime() + Double.valueOf(fraction * (trajEnd.getTime() - trajStart.getTime())).longValue();
        Coordinate lonlatPt = lonLatPoint(tmpResPt);
        return new Trajectory(lonlatPt.getX(), lonlatPt.getY(), time, hei);
    }

    /**
     * 查找数组中最接近target的元素索引
     * int[] array = {1,4,7,9};
     * int target = 5;
     * ret 1
     *
     * @param array
     * @param target
     * @return
     */
    public int findInsertionPosition(Trajectory[] array, long target) {
        int left = 0;
        int right = array.length - 1;
        int mid = -1;
        while (left < right - 1) {// 查找插入位置
            mid = left + (right - left) / 2;
            if (target < array[mid].getTime()) {
                right = mid;
            } else if (target > array[mid].getTime()) {
                left = mid;
            } else {
                left = mid;
                break;
            }
        }
        if (target == array[right].getTime()) {
            left = right;
        }
        return left;
    }

    /**
     * 从已知的轨迹关键点上进行点位采样：采样规则为：从当前关键点的第一个坐标点的时间到timeEnd，采样ptNum个点。
     *
     * @param coords  关键点 坐标单位：经纬度
     * @param timeEnd 采集的截止时间 时间单位：时间戳（秒）
     * @param ptNum   采集的点位数量
     * @return
     */
    public Trajectory[] resamplePts(Trajectory[] coords, long timeEnd, int ptNum) throws FactoryException, TransformException {
        List<Trajectory> retLst = new ArrayList<>();
        Map<String, Trajectory> timeAndCoords = new HashMap<>();//时间：轨迹点，用于关键点识别
        for (int i = 0; i < coords.length; i++) {
            Trajectory trajPt = coords[i];
            timeAndCoords.put(String.valueOf(trajPt.getTime()), trajPt);//关键时间索引
        }
        convertPlane(coords);
        retLst.add(coords[0]);
        LineString lineString = lineString(coords);
        LocationIndexedLine locationIndexedLine = new LocationIndexedLine(lineString);
        Map<String, Map<String, String>> timeAndProps = timeProsMap(coords, timeEnd, ptNum);//时间和长度的关系，不包含第一个时间（起始关键时间）
        Iterator<Map.Entry<String, Map<String, String>>> iter = timeAndProps.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<String, Map<String, String>> timeAndProp = iter.next();
            String time = timeAndProp.getKey();
            Map<String, String> prosOfTime = timeAndProp.getValue();
            double lengthOfTime = Double.valueOf(prosOfTime.get("length"));
            Coordinate tmpResPt = locationIndexedLine.extractPoint(LengthLocationMap.getLocation(lineString, lengthOfTime));//等距采样坐标
            if (timeAndCoords.containsKey(time)) {
                retLst.add(timeAndCoords.get(time));
            } else {
                double heiOfTime = Double.valueOf(prosOfTime.get("hei"));
                retLst.add(new Trajectory(tmpResPt.getX(), tmpResPt.getY(), Long.valueOf(time), heiOfTime));//米
            }
        }
        retLst.sort(new Comparator<Trajectory>() {
            @Override
            public int compare(Trajectory t1, Trajectory t2) {
                return Long.valueOf(t1.getTime() - t2.getTime()).intValue();
            }
        });
        Trajectory[] ret = retLst.toArray(new Trajectory[retLst.size()]);
        convertLonLat(ret);
        return ret;
    }

    private Map<String, Map<String, String>> timeProsMap(Trajectory[] coords, long timeEnd, int ptNum) {
        long startTime = coords[0].getTime();
        int timestep = Double.valueOf((timeEnd - startTime) * 1.0 / ptNum).intValue();
        List<Long> time = new ArrayList<>();
        for (int i = 0; i < ptNum; i++) {
            time.add(startTime + timestep * (i + 1));
        }
        Double[] keyLengths = length(coords);
        int length = coords.length;
        Map<String, Map<String, String>> ret = new HashMap<>();//时间：长度
        for (int i = 0; i < length - 1; i++) {
            long curstartKeyTime = coords[i].getTime();
            long curendKeyTime = coords[i + 1].getTime();
            double curSegLength = keyLengths[i + 1] - keyLengths[i];
            for (int j = 0; j < time.size(); j++) {
                Long curtime = time.get(j);
                if (curstartKeyTime < curtime && curtime < curendKeyTime) {//区间时间需采样，将采样点收集
                    Map<String, String> val = new HashMap<>();
                    double fraction = (curtime - curstartKeyTime) * 1.0 / (curendKeyTime - curstartKeyTime);
                    val.put("fraction", String.valueOf(fraction));
                    val.put("length", String.valueOf((keyLengths[i] + fraction * curSegLength)));
                    val.put("hei", String.valueOf(coords[i].getAlt() + fraction * (coords[i + 1].getAlt() - coords[i].getAlt())));
                    ret.put(curtime + "", val);//长度线性
                } else if (curtime > curendKeyTime) {//采集关键点即可
                    Map<String, String> val = new HashMap<>();
                    val.put("fraction", "1");
                    val.put("length", String.valueOf(keyLengths[i]));
                    val.put("hei", String.valueOf(coords[i + 1].getAlt()));
                    ret.put(curendKeyTime + "", val);
                }
            }
        }
        return ret;
    }

    private Double[] length(Trajectory[] coords) {
        Coordinate[] coordinates = new Coordinate[coords.length];
        for (int i = 0; i < coords.length; i++) {
            Trajectory trajectoryPt = coords[i];
            coordinates[i] = new Coordinate(trajectoryPt.getX(), trajectoryPt.getY());
        }
        LineString linearString = GeoUtil.buildLineString(coordinates);
        LengthIndexedLine indexedLine = new LengthIndexedLine(linearString);
        Double[] ret = new Double[coords.length];
        for (int i = 0; i < coords.length; i++) {
            ret[i] = indexedLine.indexOf(linearString.getCoordinateN(i));
        }
        return ret;
    }

    /**
     * 平面坐标计算
     *
     * @param coords 坐标单位：经纬度
     * @return 二维线，坐标单位：米
     */
    private LineString planeLineString(Trajectory[] coords) throws FactoryException, TransformException {
        Coordinate[] ret = new Coordinate[coords.length];
        for (int i = 0; i < coords.length; i++) {
            Trajectory trajectoryPt = coords[i];
            ret[i] = new Coordinate(trajectoryPt.getX(), trajectoryPt.getY());
        }
        LineString geometry = (LineString) ProjTools.projEquidistantGeometry(GeoUtil.buildLineString(ret));
        return geometry;
    }

    /**
     * 格式转换，输入和输出坐标单位保持一致
     *
     * @param coords
     * @return 二维线，
     */
    private LineString lineString(Trajectory[] coords) throws FactoryException, TransformException {
        Coordinate[] ret = new Coordinate[coords.length];
        for (int i = 0; i < coords.length; i++) {
            Trajectory trajectoryPt = coords[i];
            ret[i] = new Coordinate(trajectoryPt.getX(), trajectoryPt.getY());
        }
        LineString geometry = GeoUtil.buildLineString(ret);
        return geometry;
    }

    private Coordinate planePoint(Coordinate coord) throws FactoryException, TransformException {
        Point geometry = (Point) ProjTools.projEquidistantGeometry(GeoUtil.buildPoint(coord));
        return geometry.getCoordinate();
    }

    private Coordinate lonLatPoint(Coordinate coord) throws FactoryException, TransformException {
        Point geometry = (Point) ProjTools.projEquidistantRervtGeometry(GeoUtil.buildPoint(coord));
        return geometry.getCoordinate();
    }

    /**
     * 将平面坐标转换为经纬度
     *
     * @param coords 坐标类型：米
     */
    private void convertLonLat(Trajectory[] coords) throws FactoryException, TransformException {
        Coordinate[] ret = new Coordinate[coords.length];
        for (int i = 0; i < coords.length; i++) {
            Trajectory trajectoryPt = coords[i];
            ret[i] = new Coordinate(trajectoryPt.getX(), trajectoryPt.getY());
        }
        LineString geometry = (LineString) ProjTools.projEquidistantRervtGeometry(GeoUtil.buildLineString(ret));
        for (int i = 0; i < coords.length; i++) {
            Coordinate coordinateN = geometry.getCoordinateN(i);
            coords[i].setX(coordinateN.getX());
            coords[i].setY(coordinateN.getY());
        }
    }

    /**
     * 将经纬度转换为平面坐标
     *
     * @param coords 坐标类型：经纬度
     */
    private void convertPlane(Trajectory[] coords) throws FactoryException, TransformException {
        Coordinate[] ret = new Coordinate[coords.length];
        for (int i = 0; i < coords.length; i++) {
            Trajectory trajectoryPt = coords[i];
            ret[i] = new Coordinate(trajectoryPt.getX(), trajectoryPt.getY());
        }
        LineString geometry = (LineString) ProjTools.projEquidistantGeometry(GeoUtil.buildLineString(ret));
        for (int i = 0; i < coords.length; i++) {
            Coordinate coordinateN = geometry.getCoordinateN(i);
            coords[i].setX(coordinateN.getX());
            coords[i].setY(coordinateN.getY());
        }
    }

    /**
     * 计算两个点之间的距离
     *
     * @param coordinate1 坐标单位：米
     * @param coordinate2 坐标单位：米
     * @return
     */
    private double disBetween2Pt(Coordinate coordinate1, Coordinate coordinate2) {
        return Length.ofLine(new CoordinateArraySequence(new Coordinate[]{coordinate1, coordinate2}));
    }

//    public static void main1(String[] args) throws FactoryException, TransformException {
//        long start = System.currentTimeMillis();
//        JoinedTraj joinedTraj = new JoinedTraj();
//        //============================准备敌机参数============================
//        System.out.println("============================准备敌机参数============================");
//        GeometryFactory factory = new GeometryFactory();
//        Point aPoint = (Point)ProjTools.projEquidistantGeometry(factory.createPoint(new Coordinate(130,25)));//统一单位为米，该步骤非常重要
//
//        Coordinate aStartPt = new Coordinate(aPoint.getX(), aPoint.getY());
//        long aTimeStamp = joinedTraj.getTimestamp( 2024, 4, 23, 12, 30, 30);
//        double aSpeed = 500;
//        System.out.println("敌机出发位置: " + factory.createPoint(new Coordinate(130,25)).toText() + ", 出发时间: " + joinedTraj.getTime(aTimeStamp) + ", 飞行速度: " + aSpeed + "m/s.");
//
//        Coordinate[] coordAry = new Coordinate[4];
//        coordAry[0] = new Coordinate(130,25);
//        coordAry[1] = new Coordinate(131,30);
//        coordAry[2] = new Coordinate(132,33);
//        coordAry[3] = new Coordinate(127,45);
//        LineString aLineString = factory.createLineString(coordAry);
//        System.out.println("敌机预测轨迹: " + aLineString.toText() + ".");
//
//        LineString aTraj = (LineString)ProjTools.projEquidistantGeometry(aLineString);//统一单位为米，该步骤非常重要
//        //============================准备敌机参数============================
//
//        //============================准备友机参数============================
//        System.out.println("============================准备友机参数============================");
//        Point bPoint = (Point)ProjTools.projEquidistantGeometry(factory.createPoint(new Coordinate(125,25)));//统一单位为米，该步骤非常重要
//
//        Coordinate bStartPt = new Coordinate(bPoint.getX(), bPoint.getY());
//        long bTimeStamp = joinedTraj.getTimestamp( 2024, 4, 23, 12, 31, 5);
//        double bSpeed = 550;
//        System.out.println("友机出发位置: " + factory.createPoint(new Coordinate(125,25)).toText() + ", 出发时间: " + joinedTraj.getTime(bTimeStamp) + ", 飞行速度: " + bSpeed + "m/s.");
//        //============================准备友机参数============================
//
//        //============================接敌位置和时间计算============================
//        System.out.println("============================接敌位置和时间计算============================");
//        double joinedRadius = 5000;
//        System.out.println("接敌缓冲区: " + joinedRadius + "m.");
//        double stepSize = 1000;
//
//        CoordinateTime coordinateTime = joinedTraj.joinedLocationTime(aStartPt, aTimeStamp, aSpeed, aTraj, bStartPt, bTimeStamp, bSpeed, stepSize, joinedRadius);
//        //============================接敌位置和时间计算============================
//
//        //============================接敌区域以及单位换算计算============================
//        System.out.println("============================接敌区域以及单位换算计算============================");
//        if(coordinateTime == null){
//            System.out.println("============================根据当前配置的敌我参数,无法在预测轨迹附近接敌.============================");
//        }else{
//            //接敌位置
//            Point retPoint = (Point)ProjTools.projEquidistantRervtGeometry(factory.createPoint(coordinateTime.getCoord()));//还原单位为度
//            //接敌区域
//            Geometry joinedRegion = joinedTraj.buildJoinedRegion(coordinateTime.getCoord(), joinedRadius);
//            System.out.println("接敌位置和时间: " + retPoint.toText() + ", time:" + joinedTraj.getTime(coordinateTime.getTime()) + ";\n接敌区域: " + joinedRegion.toText());
//        }
//        //============================接敌区域以及单位换算计算============================
//        System.out.println("总计计算耗时：" + (System.currentTimeMillis()-start) + "ms");
//
//    }

//    public static void main2(String[] args) throws FactoryException, TransformException {
//        long start = System.currentTimeMillis();
//        GeometryFactory factory = new GeometryFactory();
//
//        JoinedTraj joinedTraj = new JoinedTraj();
//        //============================准备敌机参数============================
//        System.out.println("============================准备敌机参数============================");
//        Trajectory[] coords = new Trajectory[4];
//        coords[0] = new Trajectory(130,25, joinedTraj.getTimestamp( 2024, 4, 23, 12, 31, 5), 3000);
//        coords[1] = new Trajectory(131,30, joinedTraj.getTimestamp( 2024, 4, 23, 12, 51, 5), 5000);
//        coords[2] = new Trajectory(132,33, joinedTraj.getTimestamp( 2024, 4, 23, 13, 31, 5), 7000);
//        coords[3] = new Trajectory(127,45, joinedTraj.getTimestamp( 2024, 4, 23, 14, 51, 5), 9000);
//        //============================准备敌机参数============================
//
//        //============================准备友机参数============================
//        System.out.println("============================准备友机参数============================");
//        Coordinate bStartPt = new Coordinate(130,35);
//        long bTimeStamp = joinedTraj.getTimestamp( 2024, 4, 23, 12, 41, 5);
//        double bSpeed = 1000;
//        System.out.println("友机出发位置: " + factory.createPoint(bStartPt).toText() + ", 出发时间: " + joinedTraj.getTime(bTimeStamp) + ", 飞行速度: " + bSpeed + "m/s.");
//
//        //============================准备友机参数============================
//
//        //============================接敌位置和时间计算============================
//        System.out.println("============================接敌位置和时间计算============================");
//        //Map<String, String> joinedLocationTime(Trajectory[] coords, Coordinate bStartPt, long bTimeStamp, double bSpeed, double stepSize, double joinedRadius)
//        double joinedRadius = 5000;
//        System.out.println("接敌缓冲区: " + joinedRadius + "m.");
//        double stepSize = 1000;
//        Map<String, String> stringStringMap = joinedTraj.joinedLocationTime(coords, bStartPt, bTimeStamp, bSpeed, stepSize, joinedRadius);
//        if(stringStringMap.size()>0){
//            System.out.println("接敌时间：" + joinedTraj.getTime(Long.valueOf(stringStringMap.get("time"))) + ";接敌区域：" + stringStringMap.get("region") + ";接敌高度：" + stringStringMap.get("hei") + ".");
//        }else{
//            System.out.println("============================根据当前配置的敌我参数,无法在预测轨迹附近接敌.============================");
//        }
//        //============================接敌位置和时间计算============================
//    }

//    public static void main(String[] args) throws FactoryException, TransformException {
//        JoinedTraj joinedTraj = new JoinedTraj();
//        Trajectory[] coords = new Trajectory[4];
//        coords[0] = new Trajectory(130,25, joinedTraj.getTimestamp( 2024, 4, 23, 12, 31, 5), 3000);
//        coords[1] = new Trajectory(131,30, joinedTraj.getTimestamp( 2024, 4, 23, 12, 51, 5), 5000);
//        coords[2] = new Trajectory(132,33, joinedTraj.getTimestamp( 2024, 4, 23, 13, 31, 5), 7000);
//        coords[3] = new Trajectory(127,45, joinedTraj.getTimestamp( 2024, 4, 23, 14, 51, 5), 9000);
//        long timeStart = joinedTraj.getTimestamp( 2024, 4, 23, 12, 41, 5);
//        long timeEnd = joinedTraj.getTimestamp( 2024, 4, 23, 12, 55, 5);
//        int ptNum = 3;
//        Trajectory[] trajectories = joinedTraj.resamplePts(coords, timeStart, timeEnd, ptNum);
//        System.out.println("");
//        for(int i=0;i<trajectories.length;i++){
//            Trajectory trajectory = trajectories[i];
//            System.out.println("lon:" + trajectory.getX() + ", lat:" + trajectory.getY() + ", alt:" +trajectory.getAlt() + " time: " + joinedTraj.getTime(trajectory.getTime()));
//            /**
//             * lon:130.5, lat:27.499999999999996, alt:4000.0 time: 2024-04-23T12:41:05                               从该时刻开始采集三个点位
//             * lon:130.73333333333335, lat:28.666666666666668, alt:4466.666666666667 time: 2024-04-23T12:45:45       点位1
//             * lon:130.96666666666667, lat:29.833333333333332, alt:4933.333333333333 time: 2024-04-23T12:50:25       点位2
//             * lon:131.0, lat:29.999999999999996, alt:5000.0 time: 2024-04-23T12:51:05                                该点为轨迹上关键点（保留）
//             * lon:131.1, lat:30.299999999999997, alt:5200.0 time: 2024-04-23T12:55:05                               点位3
//             */
//        }
//
//    }

}
