package com.zb.kl.kldtskeleton.join.trj;

import org.locationtech.jts.geom.Coordinate;

/**
 * 位置时间对象
 */
public class CoordinateTime {
    private Coordinate coord;
    private long time;

    public CoordinateTime(Coordinate coord, long time) {
        this.coord = coord;
        this.time = time;
    }

    public Coordinate getCoord() {
        return coord;
    }

    public void setCoord(Coordinate coord) {
        this.coord = coord;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    @Override
    public String toString() {
        return "CoordinateTime{" +
                "x=" + coord.getX() +
                ", y=" + coord.getY() +
                ", time=" + time +
                '}';
    }
}