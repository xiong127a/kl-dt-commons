package com.zb.kl.kldtcommons.join.radar;

import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSON;
import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 计算不同雷达群扫描漏洞（盲区），并根据推荐雷达设备，给出填补漏洞的建议
 * 1.算每个雷达的平面方位，以第一个雷达为四象限坐标(0,0) 计算其余雷达坐标
 * 2.根据勾股定理计算指定高度下的雷达探测距离
 * 3.计算雷达之间的关系（相交和相切的雷达为一个区域，想离的雷达为一个区域）
 * 4.根据雷达关系划分区域
 * 5.计算雷达装备列表中的装备在指定海拔高度下的探测范围
 * 6.计算雷达群之前的最近距离，雷达群 A 于 B 的计算方式：群内只有一个雷达，以圆心为准，两个雷达时直接计算，两个以上时，以距离目标群中心点最近的两个计算，
 * 7.根据盲区大小和备选雷达探测距离计算解决建议
 */
public class RadarDetect {

    /**
     * @param radars                  现有雷达
     * @param ldzbListByZbbhJsonArray 推荐雷达装备列表
     * @param height                  计算高度
     * @return
     */
    public static Map<String, String> getRadarBlindSpotInformation(ArrayList<Radar> radars, List<JSONObject> ldzbListByZbbhJsonArray, BigDecimal height) {

        // 根据关系集对雷达进行分群(组)，在指定高度相连接（通过雷达扫描半径或者目视距离判断）的一组雷达为一组
        List<Set<Integer>> groupingTheoretical = groupingByType(radars, true);
        List<Set<Integer>> groupingSightDistance = groupingByType(radars, false);
        // 根据关系集对雷达进行分群(组)，在指定高度相连接（通过雷达扫描半径或者目视距离判断）的一组雷达为一组

        //封装可以填补指定高度雷达扫描漏洞的可能推荐雷达对象
        List<SpareRadar> spareRadars = new ArrayList<>();
        for (JSONObject jsonObject : ldzbListByZbbhJsonArray) {
            //JSONObject jsonObject = JSONObject.parseObject(o.toString());
            BigDecimal radarDetectionDepthByAltitude;
            if ("机载雷达".equals(jsonObject.getString("LDPTLX"))) {//雷达型号，分地面雷达和机载雷达
                radarDetectionDepthByAltitude = RadarDetect.getAirRadarDetectionDepthByAltitude(jsonObject.getDouble("YJFW"),//仰角范围
                        jsonObject.getDouble("FJFW"),//俯角范围
                        jsonObject.getDouble("GC") / 1000,//高程
                        jsonObject.getDouble("DKZDZYJL"),//探测纵深 ，雷达扫描半径
                        height.doubleValue() / 1000);
            } else {
                radarDetectionDepthByAltitude = RadarDetect.getRadarDetectionDepthByAltitude(new BigDecimal(jsonObject.getString("GC")).divide(new BigDecimal(1000)),
                        new BigDecimal(jsonObject.getString("DKZDZYJL")),//探测纵深 ，雷达扫描半径
                        height.divide(new BigDecimal(1000)));
            }
            spareRadars.add(new SpareRadar(jsonObject.get("MC").toString(), radarDetectionDepthByAltitude));//雷达名称
        }
        //封装可以填补指定高度雷达扫描漏洞的可能推荐雷达对象

        // 对实际扫描的雷达列表进行分组（相连则为一组）计算每组之间最近距离作为推荐填补漏洞的雷达对象参考值，并生成漏洞填补建议
        List<Suggest> suggestResultTheoretical = nearestDistance(groupingTheoretical, radars, spareRadars, true, height);
        String suggestResultTheoreticalStr = JSON.toJSONString(suggestResultTheoretical);
        List<Suggest> suggestResultSightDistance = nearestDistance(groupingSightDistance, radars, spareRadars, false, height);
        String suggestResultSightDistanceStr = JSON.toJSONString(suggestResultSightDistance);
        // 对实际扫描的雷达列表进行分组（相连则为一组）计算每组之间最近距离作为推荐填补漏洞的雷达对象参考值，并生成漏洞填补建议

        Map<String, String> resultMap = new HashMap<>(2);
        resultMap.put("suggestTheoretical", suggestResultTheoreticalStr);
        resultMap.put("suggestSightDistance", suggestResultSightDistanceStr);
//        RadarVo resultMap = new RadarVo();
//        resultMap.setSuggestResultTheoretical(suggestResultTheoretical);
//        resultMap.setSuggestResultSightDistance(suggestResultSightDistance);
        return resultMap;
    }

    /**
     * 计算雷达其他雷达有覆盖重叠的雷达,并返回关系集
     *
     * @param radars        雷达数据
     * @param isTheoretical 是否是计算理论值
     * @return
     */
    private static List<Set<Integer>> groupingByType(ArrayList<Radar> radars, boolean isTheoretical) {
        // 算每个雷达的平面方位，以下标为0的雷达坐标为(0,0)
        radars.get(0).setXy(new Xy(0.0, 0.0));
        for (int i = 1; i < radars.size(); i++) {
            Radar radar = radars.get(0);
            Radar radarNext = radars.get(i);
            Xy xy = bl2Xy(radar.getLon(), radar.getLat(), radarNext.getLon(), radarNext.getLat());
            radars.get(i).setXy(xy);
        }
        //System.out.println(radars);
        Map<Integer, List<Integer>> map = new HashMap<>(radars.size());
        for (int i = 0; i < radars.size(); i++) {
            Radar radar = radars.get(i);
            Xy xy = radar.getXy();
            for (int j = 0; j < radars.size(); j++) {
                List<Integer> list = map.get(i);
                Radar radar1 = radars.get(j);
                Xy xy1 = radar1.getXy();

                int intersect = intersect(xy.getX(), xy.getY(), xy1.getX(), xy1.getY(),
                        isTheoretical ? radar.getRadius() : radar.getSightDistanceRadius(),
                        isTheoretical ? radar1.getRadius() : radar1.getSightDistanceRadius());
                if (intersect != 0) {
                    if (list == null) {
                        list = new ArrayList<>();
                    }
                    list.add(j);
                }
                map.put(i, list);
            }
        }
        return grouping(map);
    }

    /**
     * 计算雷达群之前的最近距离，雷达群 A 于 B 的计算方式：群内只有一个雷达，以圆心为准，两个雷达时直接计算，两个以上时，以距离目标群中心点最近的两个计算，
     * 最后一组 无需再次参与计算
     *
     * @param grouping      分组数据
     * @param radars        雷达数据
     * @param spareRadars   推荐雷达数据
     * @param isTheoretical 是否计算理论值
     */
    private static List<Suggest> nearestDistance(List<Set<Integer>> grouping, ArrayList<Radar> radars, List<SpareRadar> spareRadars, boolean isTheoretical, BigDecimal height) {
        List<Suggest> suggestResult = new ArrayList<>();

        for (int i = 0; i < grouping.size() - 1; i++) {
            // 每一组雷达只需要计算后面的雷达即可
            Set<Integer> integers = grouping.get(i);
            Set<String> integersName = new HashSet<>();

            for (int j = i + 1; j < grouping.size(); j++) {
                //System.out.println(i + "," + j);
                integersName.clear();
                Set<Integer> integersNext = grouping.get(j);
                Set<String> integersNextName = new HashSet<>();
                Map<Double, List<Integer>> map1 = new HashMap<>();
                for (Integer integer : integers) {
                    Radar radar = radars.get(integer);
                    integersName.add(radar.getName());
                    for (Integer integer1 : integersNext) {
                        Radar radar1 = radars.get(integer1);
                        integersNextName.add(radar1.getName());
                        // 雷达之间的距离
                        double distance = getDistance(radar.getLon(), radar.getLat(), radar1.getLon(), radar1.getLat());
                        ArrayList<Integer> list = new ArrayList<>(2);
                        list.add(integer);
                        list.add(integer1);
                        // 减去雷达的覆盖半径，查找最近距离
                        map1.put(distance - radar.getRadius() - radar1.getRadius(), list);
                    }
                }
                List<Double> collect = map1.keySet().stream().sorted().collect(Collectors.toList());
                List<Integer> integers1 = map1.get(collect.get(0));
                Radar radar = radars.get(integers1.get(0));
                Radar radar1 = radars.get(integers1.get(1));
                double distance = getDistance(radar.getLon(), radar.getLat(), radar1.getLon(), radar1.getLat());
//                double v = distance - radar.getRadius() - radar1.getRadius();

                // 理论盲区距离
                double v1 = new BigDecimal(distance - radar.getRadius() - radar1.getRadius())
                        .setScale(2, RoundingMode.HALF_UP).doubleValue();
                // 视距盲区距离
                double radarv2Radius = Math.min(radar.getSightDistanceRadius(), radar.getRadius());
                double radar1v2Radius = Math.min(radar1.getSightDistanceRadius(), radar1.getRadius());
                double v2 = new BigDecimal(distance - radarv2Radius - radar1v2Radius)
                        .setScale(2, RoundingMode.HALF_UP).doubleValue();

                // 查找雷达群
                Integer radarsOne = integers1.get(0);
                Integer radarsNext = integers1.get(1);
                Set<Integer> radarGroup = integers.contains(radarsOne) ? integers : integersNext;
                Set<Integer> radarGroupNext = integers.contains(radarsNext) ? integers : integersNext;

                // 盲区描述
                String desc = radars.get(radarsOne).getName() + (radarGroup.size() > 1 ? " 雷达群 （"
                        + ArrayUtil.join(integersName.toArray(), ",") + ")"
                        + " 与 " : " 与 ")
                        + radars.get(radarsNext).getName() + (radarGroupNext.size() > 1 ? " 雷达群 （"
                        + ArrayUtil.join(integersNextName.toArray(), ",") + ")" : "")
                        + " 之间有盲区，盲区距离为 ： ";

                String lastDesc = isTheoretical ? "理论值 ： " + desc + v1 + " KM" : "视距值 ： " + desc + v2 + " KM";

                // 解决建议
                List<SpareRadar> spareRadarList = spareRadars.stream().filter(spareRadar -> new BigDecimal(v1).compareTo(spareRadar.getDistance()) < 1).collect(Collectors.toList());
                Suggest suggest = new Suggest(radars.get(integers1.get(0)).getName() + " - " + radars.get(integers1.get(1)).getName()
                        , null
                        , lastDesc
                        , spareRadarList.size() > 0 ? "建议部署" + spareRadarList.get(0).getName() : "");

                System.out.println(suggest.getDescribe());
                suggestResult.add(suggest);

            }

        }
        if (suggestResult.size() == 0) {
            Suggest suggest = new Suggest("选定的雷达在 " + height + " 米的高度下无盲区"
                    , null
                    , "选定的雷达在 " + height + " 米的高度下无盲区"
                    , null);

            System.out.println(suggest.getDescribe());
            suggestResult.add(suggest);
        }
        return suggestResult;
    }

    /**
     * 雷达视距算法 0.8(4.12(√h1 + √h2))
     *
     * @param h1 雷达部署高度
     * @param h2 目标高度
     * @return
     */
    public static BigDecimal sightDistance(BigDecimal h1, BigDecimal h2) {
        // 0.8(4.12(√h1 + √h2))
        BigDecimal add = RadarDetect.sqrt(h1, 2).add(RadarDetect.sqrt(h2, 2));
        return new BigDecimal("4.12").multiply(add).multiply(new BigDecimal("0.8"));
    }

    /**
     * 探测范围融合建议雷达推荐列表
     */
    private static class SpareRadar {
        private String name;
        private BigDecimal distance;

        public String getName() {
            return name;
        }

        public BigDecimal getDistance() {
            return distance;
        }

        public SpareRadar(String name, BigDecimal distance) {
            this.name = name;
            this.distance = distance;
        }
    }

    /**
     * 将解析好的四象限雷达坐标分片：
     * 输入 ==> {0=[0, 1, 2], 1=[0, 1, 2], 2=[0, 1, 2, 3], 3=[2, 3], 4=[4, 5], 5=[4, 5], 6=[6], 7=[7, 8], 8=[7, 8]}
     * 输出 ==> [[0, 1, 2, 3], [4, 5], [6], [7, 8]]
     *
     * @param map
     * @return
     */
    private static List<Set<Integer>> grouping(Map<Integer, List<Integer>> map) {

        List<Set<Integer>> list = new ArrayList<>();
        HashMap<String, Set<Integer>> hashMap = new HashMap<>();
        for (Map.Entry<Integer, List<Integer>> listEntry : map.entrySet()) {
            List<Integer> value = listEntry.getValue();
            Set<Integer> set = new HashSet<>();
            for (Map.Entry<Integer, List<Integer>> listEntry1 : map.entrySet()) {
                List<Integer> value1 = listEntry1.getValue();
                if (Collections.disjoint(value, value1)) {
                    continue;
                }
                set.addAll(value1);
            }
            String join = ArrayUtil.join(set.toArray(), ",");
            hashMap.putIfAbsent(join, set);

        }
        for (Map.Entry<String, Set<Integer>> listEntry : hashMap.entrySet()) {
            list.add(listEntry.getValue());
        }
        return list;
    }

    /**
     * 以 a 点的经纬度 为二维坐标系的原点 (0,0) 将 b 点的经纬度转换为二维坐标
     *
     * @param al A 点的经度
     * @param ab A 点的维度
     * @param bl B 点的经度
     * @param bb B 点的维度
     */
    private static Xy bl2Xy(double al, double ab, double bl, double bb) {
        /**
         * 1 计算 B 点到 A 点的 纵向垂直距离 （同一经度下的维度距离） 作为 坐标X 如果 B 的经度大于 A 的维度则取相反数 相等则是0
         * 2 计算 B 点到 A 点的 横向垂直距离 （同一维度下的经度距离） 作为 坐标Y 如果 B 的维度大于 A 的经度则取相反数 相等则是0
         */
        // 1
        double x = bl < al ? -getDistance(al, ab, bl, ab) : getDistance(al, ab, bl, ab);
        double y = bb < ab ? -getDistance(al, ab, al, bb) : getDistance(al, ab, al, bb);
        return new Xy(x, y);

    }

    //赤道半径
    private static final double EARTH_RADIUS = 6378137;

    private static double rad(double d) {
        return d * Math.PI / 180.0;
    }

    /**
     * 计算经纬度之间的距离
     *
     * @param lon1
     * @param lat1
     * @param lon2
     * @param lat2
     * @return
     */
    private static double getDistance(double lon1, double lat1, double lon2, double lat2) {
        double radLat1 = rad(lat1);
        double radLat2 = rad(lat2);
        double a = radLat1 - radLat2;
        double b = rad(lon1) - rad(lon2);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) + Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
        s = s * EARTH_RADIUS;
        //单位千米，保留两位小数
        return new BigDecimal(s / 1000).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 计算给定高度下的雷达覆盖纵深
     * radarLng 雷达部署经度
     * radarLat 雷达部署维度
     *
     * @param radarAltitude       雷达部署海拔高度
     * @param detectionDepth      探测纵深 (km)
     * @param calculationAltitude 需要计算的海拔高度
     * @return
     */
    public static BigDecimal getRadarDetectionDepthByAltitude(/** BigDecimal radarLng, BigDecimal radarLat,*/BigDecimal radarAltitude,
                                                              BigDecimal detectionDepth, BigDecimal calculationAltitude) {
        // 获取雷达高度与待计算海拔高的的差值
        BigDecimal subtract = calculationAltitude.subtract(radarAltitude);
        // 使用勾股定理计算出指定海拔高度下雷达的探测纵深
        return pyclony(subtract, detectionDepth);
    }

    /**
     * 空中预警机
     * 根据俯角计算最低垂直探测距离，如果待计算海拔高度低于 （预警机部署海拔 - 最低垂直探测距离），则探测距离为 0
     * 根据仰角计算最高垂直探测距离，如果待计算海拔高度高于 （预警机部署海拔 + 最高垂直探测距离），则探测距离为 0
     * 其余情况正常计算探测距离
     *
     * @param YJFW                仰角范围
     * @param FJFW                俯角范围
     * @param radarAltitude       – 雷达部署海拔高度
     * @param detectionDepth      探测纵深
     * @param calculationAltitude 需要计算的海拔高度
     * @return
     */
    public static BigDecimal getAirRadarDetectionDepthByAltitude(double YJFW, double FJFW,
                                                                 double radarAltitude, double detectionDepth, double calculationAltitude) {
        // 根据俯角计算最低垂直探测距离 a = sin(α)*c
        double YJJL = Math.sin(Math.toRadians(YJFW)) * detectionDepth;
        System.out.println(YJJL);
        if (calculationAltitude < (radarAltitude - YJJL)) {
            return BigDecimal.ZERO;
        }
        // 根据仰角计算最高垂直探测距离
        double FJJL = Math.sin(Math.toRadians(FJFW)) * detectionDepth;
        if (calculationAltitude > (radarAltitude + FJJL)) {
            return BigDecimal.ZERO;
        }

        return getRadarDetectionDepthByAltitude(new BigDecimal(radarAltitude), new BigDecimal(detectionDepth), new BigDecimal(calculationAltitude));
    }

    /**
     * 勾股定理 计算 b 边（长直角边）的长度  b = sqrt{c^2 - a^2}
     *
     * @param a 短的直角边
     * @param c 斜边
     * @return
     */
    private static BigDecimal pyclony(BigDecimal a, BigDecimal c) {
        BigDecimal subtract = c.multiply(c).subtract(a.multiply(a));
        if (subtract.signum() < 1) {
            return BigDecimal.ZERO;
        }

        return sqrt(subtract, 2);
    }

    /**
     * 开方（牛顿迭代法）
     * 标准差 σ=sqrt(s^2)
     * 结果精度：scale
     * 牛顿迭代法求大数开方
     *
     * @param value
     * @param scale
     * @return
     */
    public static BigDecimal sqrt(BigDecimal value, int scale) {
        BigDecimal num2 = BigDecimal.valueOf(2);
        int precision = 100;
        MathContext mc = new MathContext(precision, RoundingMode.HALF_UP);
        BigDecimal deviation = value;
        int cnt = 0;
        while (cnt < precision) {
            deviation = (deviation.add(value.divide(deviation, mc))).divide(num2, mc);
            cnt++;
        }
        deviation = deviation.setScale(scale, RoundingMode.HALF_UP);
        return deviation;

    }

    private static int intersect(double x1, double y1, double x2, double y2, double circleR1, double circleR2) {
        //判断元是否相交 半径和等于圆心距 相切 半径和 小于圆心距 相离 半径和大于圆心距 相交
        //圆心距+小圆半径 小于大圆半径 是包含关系否则相交

        //求两点距离 既是圆心距
        double d = Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));

        if (circleR1 + circleR2 < d) {
//                System.out.println("两圆相离");
            return 0;
        } else if (circleR1 + circleR2 == d) {
//                System.out.println("两圆相切");
            return 1;
        } else {//if (circleR1 + circleR2 > d)
//                System.out.println("两圆相交");
            return -1;
        }
    }

    /**
     * 线段与圆的位置关系 公式 d=|Ax0+By0+C|/√(A^2+B^2)
     *
     * @param x1 线段起点X
     * @param y1 线段起点Y
     * @param x2 线段终点X
     * @param y2 线段终点Y
     * @param cx 圆的X
     * @param cy 圆的Y
     * @param r  圆的半径
     */
    private static int myLineCircle(double x1, double y1, double x2, double y2, double cx, double cy, double r) {

        double a = y2 - y1;
        double b = x1 - x2;
        double c = x2 * y1 - x1 * y2;

        double d = Math.abs(a * cx + b * cy + c) / Math.sqrt(a * a + b * b);

        //            d > r System.out.println("圆和直线的关系是：相离");
        //            d < r System.out.println("圆和直线的关系是：相交");
        //            d == r System.out.println("圆和直线的关系是：相切");
        return Double.compare(d, r);
    }

}
