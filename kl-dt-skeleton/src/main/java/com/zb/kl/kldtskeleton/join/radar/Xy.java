package com.zb.kl.kldtskeleton.join.radar;

/**
 * 四象限坐标类
 */
public class Xy {
    private Double X;
    private Double Y;

    public Xy(Double x, Double y) {
        X = x;
        Y = y;
    }

    public Double getX() {
        return X;
    }

    public void setX(Double x) {
        X = x;
    }

    public Double getY() {
        return Y;
    }

    public void setY(Double y) {
        Y = y;
    }

    @Override
    public String toString() {
        return "Xy : (" + X + "," + Y + ")";
    }
}