package com.zb.kl.kldtskeleton.join.trj;

import java.util.Map;

/**
 * 轨迹点
 */
public class Trajectory {
    double X;//横坐标
    double Y;//纵坐标
    long time;//时间
    double alt;//高度
    Map<String, Object> properties;//其他属性

    public Trajectory(double x, double y, long time, double alt) {
        setX(x);
        setY(y);
        setTime(time);
        setAlt(alt);
    }

    public double getX() {
        return X;
    }

    public void setX(double x) {
        X = x;
    }

    public double getY() {
        return Y;
    }

    public void setY(double y) {
        Y = y;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public double getAlt() {
        return alt;
    }

    public void setAlt(double alt) {
        this.alt = alt;
    }

    public Map<String, Object> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties;
    }
}
