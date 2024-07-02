package com.zb.kl.kldtcommons.utils;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.time.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Drools工具类
 */
@Slf4j
public class DroolsUtil {

    /**
     * 判断str1是否与str2相等
     * @param str1
     * @param str2
     * @return
     */
    public static Boolean equals(Object str1, Object str2){
        Boolean flag = false;
        try {
            if (str1 instanceof Double){
                DecimalFormat decimalFormat = new DecimalFormat("###################.###########");
                str1 = decimalFormat.format(str1);
            } else if (str1 instanceof String){
                str1 = str1.toString();
            } else if (str1 instanceof Integer){
                str1 = str1.toString();
            }

            if (str2 instanceof Double){
                DecimalFormat decimalFormat = new DecimalFormat("###################.###########");
                str2 = decimalFormat.format(str2);
            } else if (str2 instanceof String){
                str2 = str2.toString();
            } else if (str2 instanceof Integer){
                str2 = str2.toString();
            }

            if (str1.equals(str2)){
                flag = true;
            }
        } catch (Exception e) {
        }
        return flag;
    }

    /*****************************************日期运算-Start*************************************************/
    /**
     * 获取指定日期+偏移分钟后的日期值
     * @param dateTimeStr 支持格式:20221107100000、2022-11-05 9:00:00等
     * @param minutes 字符串类型,单位:分,可传多个如:10,10,10
     * @return dateTimeStr+dateminutes后的日期,上面计算出是2022-11-05 9:30:00
     */
    public static Date getDateTimeAfter(String dateTimeStr, Object... minutes){
        try {
            if (StringUtils.isEmpty(dateTimeStr) || minutes == null){
                return null;
            }
            Date convertedDate = DateUtil.parse(dateTimeStr);
            Calendar current = Calendar.getInstance();
            current.setTime(convertedDate);
            for (Object minute : minutes) {
                Integer minuteInteger = null;
                if (minute instanceof Double){
                    minuteInteger = ((Double) minute).intValue();
                } else if (minute instanceof String){
                    minuteInteger = Integer.valueOf((String) minute);
                } else if (minute instanceof Integer){
                    minuteInteger = (Integer) minute;
                }
                current.add(Calendar.MINUTE, minuteInteger);
            }
            return current.getTime();
        } catch (Exception e) {
            //log.error("getDateTimeAfter异常,原因={}", e);
            return null;
        }
    }

    /**
     * 获取指定日期+偏移分钟前的日期值
     * @param dateTimeStr 支持格式:20221107100000、2022-11-05 9:00:00等
     * @param minutes 字符串类型,单位:分,可传多个如:10,10,10
     * @return dateTimeStr+dateminutes后的日期,上面计算出是2022-11-05 09:30:00
     */
    public static Date getDateTimeBefore(String dateTimeStr, Object... minutes){
        try {
            if (StringUtils.isEmpty(dateTimeStr) || minutes == null){
                return null;
            }
            Date convertedDate = DateUtil.parse(dateTimeStr);
            Calendar current = Calendar.getInstance();
            current.setTime(convertedDate);
            for (Object minute : minutes) {
                Integer minuteInteger = null;
                if (minute instanceof Double){
                    minuteInteger = ((Double) minute).intValue();
                } else if (minute instanceof String){
                    minuteInteger = Integer.valueOf((String) minute);
                } else if (minute instanceof Integer){
                    minuteInteger = (Integer) minute;
                }
                current.add(Calendar.MINUTE, -minuteInteger);
            }
            return current.getTime();
        } catch (Exception e) {
            log.error("getDateTimeBefore异常,原因={}", e);
            return null;
        }
    }

    /**
     * 时间小于比较
     *  date1<date2 是true,否false
     * @param date1
     * @param date2
     * @return
     */
    public static Boolean dateCompareLess(Object date1, Object date2){
        try {
            int res = DateUtil.compare(DateUtil.parse(date1.toString()), DateUtil.parse(date2.toString()));
            return res<0 ? true:false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 时间大于比较
     *  date1>date2 是true,否false
     * @param date1
     * @param date2
     * @return
     */
    public static Boolean dateCompareGreater(Object date1, Object date2){
        try {
            int res = DateUtil.compare(DateUtil.parse(date2.toString()), DateUtil.parse(date1.toString()));
            return res<0 ? true:false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 时间比较:小于等于,LE是Less、Equal首字母
     *  date1<=date2 是true,否false
     * @param date1
     * @param date2
     * @return
     */
    public static Boolean dateCompareLE(Object date1, Object date2){
        try {
            int res = DateUtil.compare(DateUtil.parse(date1.toString()), DateUtil.parse(date2.toString()));
            return res<=0 ? true:false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 时间比较:大于等于,GE是Greater、Equal首字母
     *  date1>=date2 是true,否false
     * @param date1
     * @param date2
     * @return
     */
    public static Boolean dateCompareGE(Object date1, Object date2){
        try {
            int res = DateUtil.compare(DateUtil.parse(date2.toString()), DateUtil.parse(date1.toString()));
            return res<=0 ? true:false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 计算两个时间相差分钟数
     * @param date1
     * @param date2
     * @return 毫秒
     */
    public static Long dateRange(Object date1, Object date2){
        try {
            Long result =  DateUtil.between(DateUtil.parse(date1.toString()), DateUtil.parse(date2.toString()), DateUnit.MINUTE);
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * contains比较
     *
     * @param obj1
     * @param obj1
     * @return 毫秒
     */
    public static boolean contains(Object obj1, Object obj2){
        String obj1Str = String.valueOf(obj1);
        String obj2Str = String.valueOf(obj2);
        if(StringUtils.isNotEmpty(obj1Str) && StringUtils.isNotEmpty(obj2Str) && obj1Str.contains(obj2Str)){
            return true;
        }
        return false;
    }

    /**
     * 前置包含
     *
     * @param obj1
     * @param obj1
     * @return 毫秒
     */
    public static boolean prefixContains(Object obj1, Object obj2){
        String obj1Str = String.valueOf(obj1);
        String obj2Str = String.valueOf(obj2);
        if(StringUtils.isNotEmpty(obj1Str) && StringUtils.isNotEmpty(obj2Str) && obj1Str.startsWith(obj2Str)){
            return true;
        }
        return false;
    }

    /**
     * noContains比较
     *
     * @param obj1
     * @param obj1
     * @return 毫秒
     */
    public static boolean noContains(Object obj1, Object obj2){
        String obj1Str = String.valueOf(obj1);
        String obj2Str = String.valueOf(obj2);
        if(StringUtils.isNotEmpty(obj1Str) && StringUtils.isNotEmpty(obj2Str) && !obj1Str.contains(obj2Str)){
            return true;
        }
        return false;
    }

    /**
     * memberOf比较
     *
     * @param obj1
     * @param obj1
     * @return 毫秒
     */
    public static boolean memberOf(Object obj1, Object obj2){
        String obj1Str = String.valueOf(obj1);
        String obj2Str = String.valueOf(obj2);
        if(StringUtils.isNotEmpty(obj1Str) && StringUtils.isNotEmpty(obj2Str) && obj2Str.contains(obj1Str)){
            return true;
        }
        return false;
    }

    /**
     * 数组转换为List（推荐使用）
     *
     * @param arr 数组
     * @return List
     */
    public static List array2List(Object[] arr) {
        List list =  new ArrayList();
        if (arr ==  null)  return list;
        for ( int i = 0; i < arr.length; i++) {
            Object obj = arr[i];
            if (obj instanceof Integer){
                list.add(obj);
            }else if (obj instanceof String){
                Integer minuteInt;
                try {
                    minuteInt = Integer.parseInt(((String) obj).trim());
                } catch (Exception e) {
                    //字符串中有非数字转换失败时直接给个0,如"123fesf"
                    minuteInt = 0;
                    log.error("array2List入参中有非数字字符串,入参={}", JSON.toJSON(arr));
                }
                list.add(minuteInt);
            }
        }
        return list;
    }

    /**
     * 获取国际时间,比北京时间早8小时
     * @return
     */
    public static Date utcDate(){
        LocalDateTime localDateTime = LocalDateTime.now(ZoneOffset.UTC);
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zonedDateTime = localDateTime.atZone(zoneId);
        Instant instant = zonedDateTime.toInstant();
        return Date.from(instant);
    }

    /**
     * 获取北京时间
     * @return
     */
    public static Date bjDate(){
        return new Date();
    }

    /*public static String calculate(String input) {
        String[] params = input.split("[+-]"); // 使用正则表达式分割输入参数
        DateTime date = DateUtil.parse(params[0]); // 第一个参数是日期字符串

        for (int i = 1; i < params.length; i++) {
            int offset = Integer.parseInt(params[i]); // 数字参数
            if (input.charAt(params[i].length()) == '+') {
                date = DateUtil.offsetMinute(date, offset); // 日期和“+”数字挨着时，计算日期向后偏移分钟数后的日期
            } else if (input.charAt(params[i].length()) == '-') {
                date = DateUtil.offsetMinute(date, -offset); // 日期和“-”数字挨着时，计算日期向前偏移分钟数后的日期
            } else {
                DateTime nextDate = DateUtil.parse(params[i]);
                long diffInMinutes = DateUtil.between(date, nextDate, DateUnit.MINUTE); // 两个日期挨着时，计算相差分钟数
                return String.valueOf(diffInMinutes);
            }
        }

        return DateUtil.format(date, "yyyy-MM-dd HH:mm:ss");
    }*/

    /*****************************************日期运算-End*************************************************/

    /*****************************************对象类型转换-START*************************************************/
    /**
     * 转换为Double类型
     * @param obj
     * @return
     */
    public static Double parseDouble(Object obj){
        try {
            if (obj == null){
                return null;
            }
            String str = String.valueOf(obj);
            int dotIndex = str.indexOf('.');
            if (dotIndex != -1) {
                String decimalPart = str.substring(dotIndex + 1);
                if (decimalPart.length() > 2) {
                    // 四舍五入保留2位
                    return NumberUtil.round(str, 2).doubleValue();
                }
            }
            return Double.parseDouble(str);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 转换为Integer类型
     * @param obj
     * @return
     */
    public static Integer parseInt(Object obj){
        try {
            if (obj == null){
                return null;
            }
            return Integer.parseInt(obj.toString());
        } catch (Exception e) {
            return null;
        }
    }
    /*****************************************对象类型转换-END************************************************/


    /*****************************************函数-START************************************************/
    /**
     * 取最小值
     * @param num
     * @return
     */
    public static Double min(Object... num){
        try {
            List<Double> list =  new ArrayList();
            if (num ==  null)  return 0d;
            for ( int i = 0; i < num.length; i++) {
                Object obj = num[i];
                if (obj instanceof Integer){
                    list.add(((Integer) obj).doubleValue());
                }else if (obj instanceof String){
                    list.add(Double.parseDouble((String) obj));
                }else if (obj instanceof Double){
                    list.add((Double) obj);
                }
            }
            Double[] array = list.stream().toArray(Double[]::new);
            return NumberUtil.min(array);
        } catch (Exception e) {
        }
        return null;
    }

    /**
     * 取最大值
     * @param nums
     * @return
     */
    public static Double max(Object... nums){
        try {
            List<Double> list =  new ArrayList();
            if (nums ==  null)  return 0d;
            for ( int i = 0; i < nums.length; i++) {
                Object obj = nums[i];
                if (obj instanceof Integer){
                    list.add(((Integer) obj).doubleValue());
                }else if (obj instanceof String){
                    list.add(Double.parseDouble((String) obj));
                }else if (obj instanceof Double){
                    list.add((Double) obj);
                }
            }
            Double[] array = list.stream().toArray(Double[]::new);
            return NumberUtil.max(array);
        } catch (Exception e) {
        }
        return null;
    }

    /**
     * 取平均值,保留2位小数
     * @param nums
     * @return
     */
    public static Double avg(Object... nums){
        try {
            double result = 0;
            if (nums ==  null)  return 0d;
            for ( int i = 0; i < nums.length; i++) {
                Object obj = nums[i];
                if (obj instanceof Integer){
                    result += ((Integer) obj).doubleValue();
                }else if (obj instanceof String){
                    result += Double.parseDouble((String) obj);
                }else if (obj instanceof Double){
                    result += (Double) obj;
                }
            }
            return NumberUtil.div(result, nums.length, 2);
        } catch (Exception e) {
            return 0d;
        }
    }

    /**
     * 取日期字符串中的年月日
     * @param dateStr 20230424182200
     * @return 182200
     */
    public static String formatYMD(Object dateStr) {
        String dateTimeStr = "";
        try {
            Date DateTime = DateUtil.parse(dateStr.toString());
            dateTimeStr = DateUtil.format(DateTime, "yyyyMMdd");

        } catch (Exception e) {

        }
        return dateTimeStr;
    }

    /**
     * 取日期字符串中的月日
     * @param dateStr 20230424182200
     * @return 182200
     */
    public static String formatMD(Object dateStr) {
        String dateTimeStr = "";
        try {
            Date DateTime = DateUtil.parse(dateStr.toString());
            dateTimeStr = DateUtil.format(DateTime, "MMdd");
        } catch (Exception e) {

        }
        return dateTimeStr;
    }

    /*public static Long formatMD(Object dateStr) {
        String dateTimeStr = "";
        try {
            Date DateTime = DateUtil.parse(dateStr.toString());
            dateTimeStr = DateUtil.format(DateTime, "MMdd");
        } catch (Exception e) {

        }
        return Long.parseLong(dateTimeStr);
    }*/

    /**
     * 取日期字符串中的时分
     * @param dateStr 20230424182200
     * @return 1822
     */
    public static String formatHM(Object dateStr) {
        String dateTimeStr = null;
        try {
            Date DateTime = DateUtil.parse(dateStr.toString());
            dateTimeStr = DateUtil.format(DateTime, "HHmm");
        } catch (Exception e) {

        }
        return dateTimeStr;
    }

    /**
     * 格式化日期
     * @param dateStr 20230424182200
     * @return 2023-04-24 18:22:00
     */
    public static String formatDate(Object dateStr) {
        String dateTimeStr = null;
        try {
            Date DateTime = DateUtil.parse(dateStr.toString());
            dateTimeStr = DateUtil.format(DateTime, DatePattern.NORM_DATETIME_FORMAT);
        } catch (Exception e) {

        }
        return dateTimeStr;
    }

    /**
     * 按规定格式格式化日期
     * @param dateStr 20230424182200
     * @param format yyyy-MM-dd HH:mm:ss
     * @return 2023-04-24 18:22:00
     */
    public static String formatDate2(String dateStr, String format) {
        if (StrUtil.isEmpty(dateStr)){
            return "";
        }
        String dateTimeStr = null;
        try {
            Date DateTime = DateUtil.parse(dateStr);
            dateTimeStr = DateUtil.format(DateTime, format);
        } catch (Exception e) {}

        if (dateTimeStr == null){
            //Python算法传过来的时间戳带着. 如1689904668.0,要把.去掉
            if (dateStr.contains(".")){
                dateStr = dateStr.split("\\.")[0];
            }
            //处理秒级时间戳转日期,如1689904668
            if (dateStr.length() == 10){
                try {
                    Date DateTime = DateUtil.date(Long.parseLong(dateStr)*1000);
                    dateTimeStr = DateUtil.format(DateTime, format);
                }catch (Exception e){}
            }

            //处理毫秒级时间戳转日期,如1689904936591
            if (dateStr.length() == 13){
                try {
                    Date DateTime = DateUtil.date(Long.parseLong(dateStr));
                    dateTimeStr = DateUtil.format(DateTime, format);
                }catch (Exception e){}
            }
        }

        return dateTimeStr;
    }

    /*****************************************函数-END************************************************/

    public static void main(String[] args) throws ParseException {
        //System.out.println(DateUtil.parse("20221107100000"));
        //System.out.println(dateCompareLess("20221229221300", new Date()));
        //System.out.println(getDateTimeAfter("20230530141800",111));
        //System.out.println(getDateTimeAfter("20221107100000", 30, "30", "10", 20, "1  ","543gr"));
        //System.out.println(formatDate2("20230721100500", "yyyy-MM-dd HH:mm:ss"));
        //System.out.println(formatDate2("1689904936591.0", "yyyy-MM-dd HH:mm:ss"));
        //System.out.println(formatDate2("1689904936591", "yyyy-MM-dd"));
        /*System.out.println(formatDate2("20230530141800", "yyyy-MM-dd"));
        System.out.println(formatDate2("20230530141800", "HH:mm:ss"));*/


        /*System.out.println(parseDouble("32132.321313"));
        System.out.println(parseDouble("32132.5"));
        System.out.println(parseDouble("32132"));
        System.out.println(parseDouble(""));
        System.out.println(parseDouble(null));
        System.out.println(parseDouble("null"));*/

        //System.out.println(calculate("20220102120000-20220102100000-5+15"));

    }

}
