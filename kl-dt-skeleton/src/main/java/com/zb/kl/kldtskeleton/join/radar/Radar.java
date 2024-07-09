package com.zb.kl.kldtskeleton.join.radar;

/**
 * 探测范围融合 雷达类
 */
public class Radar {
    /**
     * 雷达名称
     */
    private String name;
    /**
     * 雷达经度
     */
    private double lon;
    /**
     * 雷达维度
     */
    private double lat;
    /**
     * 雷达探测距离
     */
    private double radius;

    /**
     * 雷达视距探测范围
     */
    private double sightDistanceRadius;

    private Xy xy;

    public Radar(double lon, double lat, double radius, String name, double sightDistanceRadius) {
        this.lon = lon;
        this.lat = lat;
        this.radius = radius;
        this.name = name;
        this.sightDistanceRadius = sightDistanceRadius;
    }

    public Radar(double lon, double lat) {
        this.lon = lon;
        this.lat = lat;
    }

    public Xy getXy() {
        return xy;
    }

    public void setXy(Xy xy) {
        this.xy = xy;
    }

    public double getLon() {
        return lon;
    }

    public void setLon(double lon) {
        this.lon = lon;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getSightDistanceRadius() {
        return sightDistanceRadius;
    }

    public void setSightDistanceRadius(double sightDistanceRadius) {
        this.sightDistanceRadius = sightDistanceRadius;
    }

    @Override
    public String toString() {
        return "Radar{" +
                "lon = " + lon +
                ", name = " + name +
                ", lat = " + lat +
                ", radius = " + radius +
                ", sightDistanceRadius = " + sightDistanceRadius +
                ", xy = " + xy +
                "}\n";
    }
}