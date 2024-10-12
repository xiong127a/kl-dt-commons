package com.zb.kl.kldtskeleton.utils.geom;

import org.locationtech.jts.geom.Geometry;

public class GeoModel {

    public static int dimension(Geometry geom){
        return geom.getDimension();
    }

    public static String geometryType(Geometry geom){
        return geom.getGeometryType();
    }

    public static int SRID(Geometry geom){
        return geom.getSRID();
    }

    public static Geometry envelope(Geometry geom){
        return geom.getEnvelope();
    }

    public static String asText(Geometry geom){
        return geom.toText();
    }

    public static boolean isEmpty(Geometry geom){
        return geom.isEmpty();
    }

    public static boolean isSimple(Geometry geom){
        return geom.isSimple();
    }

    public static Geometry boundary(Geometry geom){
        return geom.getBoundary();
    }

    public static boolean equals(Geometry geom, Geometry other){
        return geom.equals(other);
    }

    public static boolean disjoint(Geometry geom, Geometry other){
        return geom.disjoint(other);
    }

    public static boolean intersects(Geometry geom, Geometry other){
        return geom.intersects(other);
    }

    public static boolean touches(Geometry geom, Geometry other){
        return geom.touches(other);
    }

    public static boolean crosses(Geometry geom, Geometry other){
        return geom.crosses(other);
    }

    public static boolean within(Geometry geom, Geometry other){
        return geom.within(other);
    }

    public static boolean contains(Geometry geom, Geometry other){
        return geom.contains(other);
    }

    public static boolean overlaps(Geometry geom, Geometry other){
        return geom.overlaps(other);
    }

    public static String relate(Geometry geom, Geometry other){
        return geom.relate(other).toString();
    }

    public static double distance(Geometry geom, Geometry other){
        return geom.distance(other);
    }

    public static Geometry buffer(Geometry geom, double distance, int quadrantSegments){
        return geom.buffer(distance, quadrantSegments);
    }

    public static Geometry convexHull(Geometry geom){
        return geom.convexHull();
    }

    public static Geometry intersection(Geometry geom, Geometry other){
        return geom.intersection(other);
    }

    public static Geometry union(Geometry geom, Geometry other){
        return geom.union(other);
    }

    public static Geometry difference(Geometry geom, Geometry other){
        return geom.difference(other);
    }

    public static Geometry symDifference(Geometry geom, Geometry other){
        return geom.symDifference(other);
    }

}
