package com.zb.kl.kldtskeleton.utils.geom;

import org.locationtech.jts.geom.Coordinate;

/**
 * 球面计算
 * Spherical (great circle) geometry functions.
 */
public class SphericalUtils {
    private static final double radius = 6371e3;//地球半径

    /**
     * Returns the distance along the surface of the earth from ‘this’ point to destination point.
     *  error:0.3%
     * Uses haversine formula: a = sin²(Δφ/2) + cosφ1·cosφ2 · sin²(Δλ/2); d = 2 · atan2(√a, √(a-1)).
     *
     * @param   {LatLon} point - Latitude/longitude of destination point.
     * @param   {number} [radius=6371e3] - Radius of earth (defaults to mean radius in metres).
     * @returns {number} Distance between this point and destination point, in same units as radius.
     * @throws  {TypeError} Invalid radius.
     *
     * @example
     *   const p1 = new LatLon(52.205, 0.119);
     *   const p2 = new LatLon(48.857, 2.351);
     *   const d = p1.distanceTo(p2);       // 404.3×10³ m
     *   const m = p1.distanceTo(p2, 3959); // 251.2 miles
     */
    public static double distanceTo(Coordinate coord, Coordinate other) {

        // a = sin²(Δφ/2) + cos(φ1)⋅cos(φ2)⋅sin²(Δλ/2)
        // δ = 2·atan2(√(a), √(1−a))
        // see mathforum.org/library/drmath/view/51879.html for derivation

        double R = radius;
        double φ1 = toRadians(coord.getY()),  λ1 = toRadians(coord.getX());
        double φ2 = toRadians(other.getY()), λ2 = toRadians(other.getX());
        double Δφ = φ2 - φ1;
        double Δλ = λ2 - λ1;

        double a = Math.sin(Δφ/2)*Math.sin(Δφ/2) + Math.cos(φ1)*Math.cos(φ2) * Math.sin(Δλ/2)*Math.sin(Δλ/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        double d = R * c;

        return d;
    }

    /**
     * Returns the initial bearing from ‘this’ point to destination point.
     *
     * @param   {LatLon} point - Latitude/longitude of destination point.
     * @returns {number} Initial bearing in degrees from north (0°..360°).
     *
     * @example
     *   const p1 = new LatLon(52.205, 0.119);
     *   const p2 = new LatLon(48.857, 2.351);
     *   const b1 = p1.initialBearingTo(p2); // 156.2°
     */
    public static double initialBearingTo(Coordinate coord, Coordinate other) {
        if (equals(coord, other)) return 9999; // coincident points

        // tanθ = sinΔλ⋅cosφ2 / cosφ1⋅sinφ2 − sinφ1⋅cosφ2⋅cosΔλ
        // see mathforum.org/library/drmath/view/55417.html for derivation

        double φ1 = toRadians(coord.getY());
        double φ2 = toRadians(other.getY());
        double Δλ = toRadians(other.getX() - coord.getX());

        double x = Math.cos(φ1) * Math.sin(φ2) - Math.sin(φ1) * Math.cos(φ2) * Math.cos(Δλ);
        double y = Math.sin(Δλ) * Math.cos(φ2);
        double θ = Math.atan2(y, x);

        double bearing = toDegrees(θ);

        return wrap360(bearing);
    }

    /**
     * Returns final bearing arriving at destination point from ‘this’ point; the final bearing will
     * differ from the initial bearing by varying degrees according to distance and latitude.
     *
     * @param   {LatLon} point - Latitude/longitude of destination point.
     * @returns {number} Final bearing in degrees from north (0°..360°).
     *
     * @example
     *   const p1 = new LatLon(52.205, 0.119);
     *   const p2 = new LatLon(48.857, 2.351);
     *   const b2 = p1.finalBearingTo(p2); // 157.9°
     */
    public static double finalBearingTo(Coordinate coord, Coordinate other) {
        // get initial bearing from destination point to this point & reverse it by adding 180°
        double bearing = initialBearingTo(coord, other) + 180;
        return wrap360(bearing);
    }

    /**
     * Returns the midpoint between ‘this’ point and destination point.
     *
     * @param   {LatLon} point - Latitude/longitude of destination point.
     * @returns {LatLon} Midpoint between this point and destination point.
     *
     * @example
     *   const p1 = new LatLon(52.205, 0.119);
     *   const p2 = new LatLon(48.857, 2.351);
     *   const pMid = p1.midpointTo(p2); // 50.5363°N, 001.2746°E
     */
    public static Coordinate midpointTo(Coordinate coord, Coordinate other) {
        // φm = atan2( sinφ1 + sinφ2, √( (cosφ1 + cosφ2⋅cosΔλ)² + cos²φ2⋅sin²Δλ ) )
        // λm = λ1 + atan2(cosφ2⋅sinΔλ, cosφ1 + cosφ2⋅cosΔλ)
        // midpoint is sum of vectors to two points: mathforum.org/library/drmath/view/51822.html

        double φ1 = toRadians(coord.getY());
        double λ1 = toRadians(coord.getX());
        double φ2 = toRadians(other.getY());
        double Δλ = toRadians(other.getX() - coord.getX());

        // get cartesian coordinates for the two points
        double[] A = { Math.cos(φ1), 0, Math.sin(φ1) }; // place point A on prime meridian y=0
        double[] B = { Math.cos(φ2)*Math.cos(Δλ), Math.cos(φ2)*Math.sin(Δλ), Math.sin(φ2) };

        // vector to midpoint is sum of vectors to two points (no need to normalise)
        double[] C = { A[0] + B[0], A[1] + B[1], A[2] + B[2] };

        double φm = Math.atan2(C[2], Math.sqrt(C[0]*C[0] + C[1]*C[1]));
        double λm = λ1 + Math.atan2(C[1], C[0]);

        double lat = toDegrees(φm);
        double lon = toDegrees(λm);

        return new Coordinate(lon, lat);
    }

    /**
     * Returns the point at given fraction between ‘this’ point and given point.
     *
     * @param   {LatLon} point - Latitude/longitude of destination point.
     * @param   {number} fraction - Fraction between the two points (0 = this point, 1 = specified point).
     * @returns {LatLon} Intermediate point between this point and destination point.
     *
     * @example
     *   const p1 = new LatLon(52.205, 0.119);
     *   const p2 = new LatLon(48.857, 2.351);
     *   const pInt = p1.intermediatePointTo(p2, 0.25); // 51.3721°N, 000.7073°E
     */
    public static Coordinate intermediatePointTo(Coordinate coord, Coordinate other, double fraction) {
        if (equals(coord, other)) return new Coordinate(coord.getX(), coord.getY()); // coincident points

        double φ1 = toRadians(coord.getY()), λ1 = toRadians(coord.getX());
        double φ2 = toRadians(other.getY()), λ2 = toRadians(other.getX());

        // distance between points
        double Δφ = φ2 - φ1;
        double Δλ = λ2 - λ1;
        double a = Math.sin(Δφ/2) * Math.sin(Δφ/2)
                + Math.cos(φ1) * Math.cos(φ2) * Math.sin(Δλ/2) * Math.sin(Δλ/2);
        double δ = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));

        double A = Math.sin((1-fraction)*δ) / Math.sin(δ);
        double B = Math.sin(fraction*δ) / Math.sin(δ);

        double x = A * Math.cos(φ1) * Math.cos(λ1) + B * Math.cos(φ2) * Math.cos(λ2);
        double y = A * Math.cos(φ1) * Math.sin(λ1) + B * Math.cos(φ2) * Math.sin(λ2);
        double z = A * Math.sin(φ1) + B * Math.sin(φ2);

        double φ3 = Math.atan2(z, Math.sqrt(x*x + y*y));
        double λ3 = Math.atan2(y, x);

        double lat = toDegrees(φ3);
        double lon = toDegrees(λ3);

        return new Coordinate(lon, lat);
    }

    /**
     * Returns the destination point from ‘this’ point having travelled the given distance on the
     * given initial bearing (bearing normally varies around path followed).
     *
     * @param   {number} distance - Distance travelled, in same units as earth radius (default: metres).
     * @param   {number} bearing - Initial bearing in degrees from north.
     * @param   {number} [radius=6371e3] - (Mean) radius of earth (defaults to radius in metres).
     * @returns {LatLon} Destination point.
     *
     * @example
     *   const p1 = new LatLon(51.47788, -0.00147);
     *   const p2 = p1.destinationPoint(7794, 300.7); // 51.5136°N, 000.0983°W
     */
    public static Coordinate destinationPoint(Coordinate coord, double distance, double bearing) {
        // sinφ2 = sinφ1⋅cosδ + cosφ1⋅sinδ⋅cosθ
        // tanΔλ = sinθ⋅sinδ⋅cosφ1 / cosδ−sinφ1⋅sinφ2
        // see mathforum.org/library/drmath/view/52049.html for derivation

        double δ = distance / radius; // angular distance in radians
        double θ = toRadians(bearing);

        double φ1 = toRadians(coord.getY()), λ1 = toRadians(coord.getX());

        double sinφ2 = Math.sin(φ1) * Math.cos(δ) + Math.cos(φ1) * Math.sin(δ) * Math.cos(θ);
        double φ2 = Math.asin(sinφ2);
        double y = Math.sin(θ) * Math.sin(δ) * Math.cos(φ1);
        double x = Math.cos(δ) - Math.sin(φ1) * sinφ2;
        double λ2 = λ1 + Math.atan2(y, x);

        double lat = toDegrees(φ2);
        double lon = toDegrees(λ2);

        return new Coordinate(lon, lat);
    }

    /**
     * Returns the point of intersection of two paths defined by point and bearing.
     *
     * @param   {LatLon}      p1 - First point.
     * @param   {number}      brng1 - Initial bearing from first point.
     * @param   {LatLon}      p2 - Second point.
     * @param   {number}      brng2 - Initial bearing from second point.
     * @returns {LatLon|null} Destination point (null if no unique intersection defined).
     *
     * @example
     *   const p1 = new LatLon(51.8853, 0.2545), brng1 = 108.547;
     *   const p2 = new LatLon(49.0034, 2.5735), brng2 =  32.435;
     *   const pInt = LatLon.intersection(p1, brng1, p2, brng2); // 50.9078°N, 004.5084°E
     */
    public static Coordinate intersection(Coordinate p1, double brng1, Coordinate p2, double brng2) {
        // see www.edwilliams.org/avform.htm#Intersection

        double φ1 = toRadians(p1.getY()), λ1 = toRadians(p1.getX());
        double φ2 = toRadians(p2.getY()), λ2 = toRadians(p2.getX());
        double θ13 = toRadians(brng1), θ23 = toRadians(brng2);
        double Δφ = φ2 - φ1, Δλ = λ2 - λ1;

        // angular distance p1-p2
        double δ12 = 2 * Math.asin(Math.sqrt(Math.sin(Δφ/2) * Math.sin(Δφ/2)
                + Math.cos(φ1) * Math.cos(φ2) * Math.sin(Δλ/2) * Math.sin(Δλ/2)));
        if (Math.abs(δ12) < 0.000000001) return new Coordinate(p1.getX(), p1.getY()); // coincident points

        // initial/final bearings between points
        double cosθa = (Math.sin(φ2) - Math.sin(φ1)*Math.cos(δ12)) / (Math.sin(δ12)*Math.cos(φ1));
        double cosθb = (Math.sin(φ1) - Math.sin(φ2)*Math.cos(δ12)) / (Math.sin(δ12)*Math.cos(φ2));
        double θa = Math.acos(Math.min(Math.max(cosθa, -1), 1)); // protect against rounding errors
        double θb = Math.acos(Math.min(Math.max(cosθb, -1), 1)); // protect against rounding errors

        double θ12 = Math.sin(λ2-λ1)>0 ? θa : 2*Math.PI-θa;
        double θ21 = Math.sin(λ2-λ1)>0 ? 2*Math.PI-θb : θb;

        double α1 = θ13 - θ12; // angle 2-1-3
        double α2 = θ21 - θ23; // angle 1-2-3

        if (Math.sin(α1) == 0 && Math.sin(α2) == 0) return null; // infinite intersections
        if (Math.sin(α1) * Math.sin(α2) < 0) return null;        // ambiguous intersection (antipodal/360°)

        double cosα3 = -Math.cos(α1)*Math.cos(α2) + Math.sin(α1)*Math.sin(α2)*Math.cos(δ12);

        double δ13 = Math.atan2(Math.sin(δ12)*Math.sin(α1)*Math.sin(α2), Math.cos(α2) + Math.cos(α1)*cosα3);

        double φ3 = Math.asin(Math.min(Math.max(Math.sin(φ1)*Math.cos(δ13) + Math.cos(φ1)*Math.sin(δ13)*Math.cos(θ13), -1), 1));

        double Δλ13 = Math.atan2(Math.sin(θ13)*Math.sin(δ13)*Math.cos(φ1), Math.cos(δ13) - Math.sin(φ1)*Math.sin(φ3));
        double λ3 = λ1 + Δλ13;

        double lat = toDegrees(φ3);
        double lon = toDegrees(λ3);

        return new Coordinate(lon, lat);
    }

    /**
     * Returns (signed) distance from ‘this’ point to great circle defined by start-point and
     * end-point.
     *
     * @param   {LatLon} pathStart - Start point of great circle path.
     * @param   {LatLon} pathEnd - End point of great circle path.
     * @param   {number} [radius=6371e3] - (Mean) radius of earth (defaults to radius in metres).
     * @returns {number} Distance to great circle (-ve if to left, +ve if to right of path).
     *
     * @example
     *   const pCurrent = new LatLon(53.2611, -0.7972);
     *   const p1 = new LatLon(53.3206, -1.7297);
     *   const p2 = new LatLon(53.1887, 0.1334);
     *   const d = pCurrent.crossTrackDistanceTo(p1, p2);  // -307.5 m
     */
    public static double crossTrackDistanceTo(Coordinate coord, Coordinate pathStart, Coordinate pathEnd) {
        double R = radius;

        if (equals(coord, pathStart)) return 0;

        double δ13 = distanceTo(pathStart, coord) / R;
        double θ13 = toRadians(initialBearingTo(pathStart, coord));
        double θ12 = toRadians(initialBearingTo(pathStart, pathEnd));

        double δxt = Math.asin(Math.sin(δ13) * Math.sin(θ13 - θ12));

        return δxt * R;
    }

    /**
     * Returns how far ‘this’ point is along a path from from start-point, heading towards end-point.
     * That is, if a perpendicular is drawn from ‘this’ point to the (great circle) path, the
     * along-track distance is the distance from the start point to where the perpendicular crosses
     * the path.
     *
     * @param   {LatLon} pathStart - Start point of great circle path.
     * @param   {LatLon} pathEnd - End point of great circle path.
     * @param   {number} [radius=6371e3] - (Mean) radius of earth (defaults to radius in metres).
     * @returns {number} Distance along great circle to point nearest ‘this’ point.
     *
     * @example
     *   const pCurrent = new LatLon(53.2611, -0.7972);
     *   const p1 = new LatLon(53.3206, -1.7297);
     *   const p2 = new LatLon(53.1887,  0.1334);
     *   const d = pCurrent.alongTrackDistanceTo(p1, p2);  // 62.331 km
     */
    public static double alongTrackDistanceTo(Coordinate coord, Coordinate pathStart, Coordinate pathEnd) {
        double R = radius;

        if (equals(coord, pathStart)) return 0;

        double δ13 = distanceTo(pathStart, coord) / R;
        double θ13 = toRadians(initialBearingTo(pathStart, coord));
        double θ12 = toRadians(initialBearingTo(pathStart, pathEnd));

        double δxt = Math.asin(Math.sin(δ13) * Math.sin(θ13-θ12));

        double δat = Math.acos(Math.cos(δ13) / Math.abs(Math.cos(δxt)));

        return δat*numberSign(Math.cos(θ12-θ13)) * R;
    }

    private static int numberSign(double number){
        if(number==0) return 0;
        if(number>0) return 1;
        if(number<0) return -1;
        return 0;
    }

    /**
     * Returns maximum latitude reached when travelling on a great circle on given bearing from
     * ‘this’ point (‘Clairaut’s formula’). Negate the result for the minimum latitude (in the
     * southern hemisphere).
     *
     * The maximum latitude is independent of longitude; it will be the same for all points on a
     * given latitude.
     *
     * @param   {number} bearing - Initial bearing.
     * @returns {number} Maximum latitude reached.
     */
    public static double maxLatitude(Coordinate coord, double bearing) {
        double θ = toRadians(bearing);

        double φ = toRadians(coord.getY());

        double φMax = Math.acos(Math.abs(Math.sin(θ) * Math.cos(φ)));

        return toDegrees(φMax);
    }

    /**
     * Returns the pair of meridians at which a great circle defined by two points crosses the given
     * latitude. If the great circle doesn't reach the given latitude, null is returned.
     *
     * @param   {LatLon}      point1 - First point defining great circle.
     * @param   {LatLon}      point2 - Second point defining great circle.
     * @param   {number}      latitude - Latitude crossings are to be determined for.
     * @returns {Object|null} Object containing { lon1, lon2 } or null if given latitude not reached.
     */
    public static double[] crossingParallels(Coordinate point1, Coordinate point2, double latitude) {
        if (equals(point1, point2)) return null; // coincident points

        double φ = toRadians(latitude);

        double φ1 = toRadians(point1.getY());
        double λ1 = toRadians(point1.getX());
        double φ2 = toRadians(point2.getY());
        double λ2 = toRadians(point2.getX());

        double Δλ = λ2 - λ1;

        double x = Math.sin(φ1) * Math.cos(φ2) * Math.cos(φ) * Math.sin(Δλ);
        double y = Math.sin(φ1) * Math.cos(φ2) * Math.cos(φ) * Math.cos(Δλ) - Math.cos(φ1) * Math.sin(φ2) * Math.cos(φ);
        double z = Math.cos(φ1) * Math.cos(φ2) * Math.sin(φ) * Math.sin(Δλ);

        if (z * z > x * x + y * y) return null; // great circle doesn't reach latitude

        double λm = Math.atan2(-y, x);               // longitude at max latitude
        double Δλi = Math.acos(z / Math.sqrt(x*x + y*y)); // Δλ from λm to intersection points

        double λi1 = λ1 + λm - Δλi;
        double λi2 = λ1 + λm + Δλi;

        double lon1 = toDegrees(λi1);
        double lon2 = toDegrees(λi2);
        double[] ret = {wrap180(lon1),wrap180(lon2)};
        return ret;
    }

    /* Rhumb - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -  */

    /**
     * Returns the distance travelling from ‘this’ point to destination point along a rhumb line.
     *
     * @param   {LatLon} point - Latitude/longitude of destination point.
     * @param   {number} [radius=6371e3] - (Mean) radius of earth (defaults to radius in metres).
     * @returns {number} Distance in km between this point and destination point (same units as radius).
     *
     * @example
     *   const p1 = new LatLon(51.127, 1.338);
     *   const p2 = new LatLon(50.964, 1.853);
     *   const d = p1.distanceTo(p2); //  40.31 km
     */
    public static double rhumbDistanceTo(Coordinate coord, Coordinate other) {
        // see www.edwilliams.org/avform.htm#Rhumb

        double R = radius;
        double φ1 = toRadians(coord.getY());
        double φ2 = toRadians(other.getY());
        double Δφ = φ2 - φ1;
        double Δλ = toRadians(Math.abs(other.getX() - coord.getX()));
        // if dLon over 180° take shorter rhumb line across the anti-meridian:
        if (Math.abs(Δλ) > Math.PI) Δλ = Δλ > 0 ? -(2 * Math.PI - Δλ) : (2 * Math.PI + Δλ);

        // on Mercator projection, longitude distances shrink by latitude; q is the 'stretch factor'
        // q becomes ill-conditioned along E-W line (0/0); use empirical tolerance to avoid it (note ε is too small)
        double Δψ = Math.log(Math.tan(φ2 / 2 + Math.PI / 4) / Math.tan(φ1 / 2 + Math.PI / 4));
        double q = Math.abs(Δψ) > 10e-12 ? Δφ / Δψ : Math.cos(φ1);

        // distance is pythagoras on 'stretched' Mercator projection, √(Δφ² + q²·Δλ²)
        double δ = Math.sqrt(Δφ*Δφ + q*q * Δλ*Δλ); // angular distance in radians
        double d = δ * R;

        return d;
    }

    /**
     * Returns the bearing from ‘this’ point to destination point along a rhumb line.
     *
     * @param   {LatLon}    point - Latitude/longitude of destination point.
     * @returns {number}    Bearing in degrees from north.
     *
     * @example
     *   const p1 = new LatLon(51.127, 1.338);
     *   const p2 = new LatLon(50.964, 1.853);
     *   const d = p1.rhumbBearingTo(p2); // 116.7°
     */
    public static double rhumbBearingTo(Coordinate coord, Coordinate other) {
        if (equals(coord, other)) return 999; // coincident points

        double φ1 = toRadians(coord.getY());
        double φ2 = toRadians(other.getY());
        double Δλ = toRadians(other.getX() - coord.getX());
        // if dLon over 180° take shorter rhumb line across the anti-meridian:
        if (Math.abs(Δλ) > Math.PI) Δλ = Δλ > 0 ? -(2 * Math.PI - Δλ) : (2 * Math.PI + Δλ);

        double Δψ = Math.log(Math.tan(φ2 / 2 + Math.PI / 4) / Math.tan(φ1 / 2 + Math.PI / 4));

        double θ = Math.atan2(Δλ, Δψ);

        double bearing = toDegrees(θ);

        return wrap360(bearing);
    }

    /**
     * Returns the destination point having travelled along a rhumb line from ‘this’ point the given
     * distance on the given bearing.
     *
     * @param   {number} distance - Distance travelled, in same units as earth radius (default: metres).
     * @param   {number} bearing - Bearing in degrees from north.
     * @param   {number} [radius=6371e3] - (Mean) radius of earth (defaults to radius in metres).
     * @returns {LatLon} Destination point.
     *
     * @example
     *   const p1 = new LatLon(51.127, 1.338);
     *   const p2 = p1.rhumbDestinationPoint(40300, 116.7); // 50.9642°N, 001.8530°E
     */
    public static Coordinate rhumbDestinationPoint(Coordinate coord, double distance, double bearing) {
        double φ1 = toRadians(coord.getY()), λ1 = toRadians(coord.getX());
        double θ = toRadians(bearing);

        double δ = distance / radius; // angular distance in radians

        double Δφ = δ * Math.cos(θ);
        double φ2 = φ1 + Δφ;

        // check for some daft bugger going past the pole, normalise latitude if so
        if (Math.abs(φ2) > Math.PI / 2) φ2 = φ2 > 0 ? Math.PI - φ2 : -Math.PI - φ2;

        double Δψ = Math.log(Math.tan(φ2 / 2 + Math.PI / 4) / Math.tan(φ1 / 2 + Math.PI / 4));
        double q = Math.abs(Δψ) > 10e-12 ? Δφ / Δψ : Math.cos(φ1); // E-W course becomes ill-conditioned with 0/0

        double Δλ = δ * Math.sin(θ) / q;
        double λ2 = λ1 + Δλ;

        double lat = toDegrees(φ2);
        double lon = toDegrees(λ2);

        return new Coordinate(lon, lat);
    }

    /**
     * Returns the loxodromic midpoint (along a rhumb line) between ‘this’ point and second point.
     *
     * @param   {LatLon} point - Latitude/longitude of second point.
     * @returns {LatLon} Midpoint between this point and second point.
     *
     * @example
     *   const p1 = new LatLon(51.127, 1.338);
     *   const p2 = new LatLon(50.964, 1.853);
     *   const pMid = p1.rhumbMidpointTo(p2); // 51.0455°N, 001.5957°E
     */
    public static Coordinate rhumbMidpointTo(Coordinate coord, Coordinate other) {
        // see mathforum.org/kb/message.jspa?messageID=148837

        double φ1 = toRadians(coord.getY());
        double λ1 = toRadians(coord.getX());
        double φ2 = toRadians(other.getY()), λ2 = toRadians(other.getX());

        if (Math.abs(λ2 - λ1) > Math.PI) λ1 += 2 * Math.PI; // crossing anti-meridian

        double φ3 = (φ1 + φ2) / 2;
        double f1 = Math.tan(Math.PI / 4 + φ1 / 2);
        double f2 = Math.tan(Math.PI / 4 + φ2 / 2);
        double f3 = Math.tan(Math.PI / 4 + φ3 / 2);
        double λ3 = ((λ2 - λ1) * Math.log(f3) + λ1 * Math.log(f2) - λ2 * Math.log(f1)) / Math.log(f2 / f1);

        if (!Double.isInfinite(λ3)) λ3 = (λ1 + λ2) / 2; // parallel of latitude

        double lat = toDegrees(φ3);
        double lon = toDegrees(λ3);

        return new Coordinate(lon, lat);
    }

    /* - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -  */
    /**
     * Checks if another point is equal to ‘this’ point.
     *
     * @param   {LatLon} point - Point to be compared against this point.
     * @returns {bool}   True if points have identical latitude and longitude values.
     *
     * @example
     *   const p1 = new LatLon(52.205, 0.119);
     *   const p2 = new LatLon(52.205, 0.119);
     *   const equal = p1.equals(p2); // true
     */
    public static boolean equals(Coordinate coord, Coordinate other) {
        if (Math.abs(coord.getY() - other.getY()) > 0.000000001) return false;
        if (Math.abs(coord.getX() - other.getX()) > 0.000000001) return false;
        return true;
    }

    /**
     * Constrain degrees to range -90..+90 (for latitude); e.g. -91 => -89, 91 => 89.
     *
     * @private
     * @param {number} degrees
     * @returns degrees within range -90..+90.
     */
    public static double wrap90(double degrees) {
        if (-90<=degrees && degrees<=90) return degrees; // avoid rounding due to arithmetic ops if within range
        // latitude wrapping requires a triangle wave function; a general triangle wave is
        //     f(x) = 4a/p ⋅ | (x-p/4)%p - p/2 | - a
        // where a = amplitude, p = period, % = modulo; however, JavaScript '%' is a remainder operator
        // not a modulo operator - for modulo, replace 'x%n' with '((x%n)+n)%n'
        double x = degrees, a = 90, p = 360;
        return 4*a/p * Math.abs((((x-p/4)%p)+p)%p - p/2) - a;
    }

    /**
     * Constrain degrees to range -180..+180 (for longitude); e.g. -181 => 179, 181 => -179.
     *
     * @private
     * @param {number} degrees
     * @returns degrees within range -180..+180.
     */
    public static double wrap180(double degrees) {
        if (-180<=degrees && degrees<=180) return degrees; // avoid rounding due to arithmetic ops if within range
        // longitude wrapping requires a sawtooth wave function; a general sawtooth wave is
        //     f(x) = (2ax/p - p/2) % p - a
        // where a = amplitude, p = period, % = modulo; however, JavaScript '%' is a remainder operator
        // not a modulo operator - for modulo, replace 'x%n' with '((x%n)+n)%n'
        double x = degrees, a = 180, p = 360;
        return (((2*a*x/p - p/2)%p)+p)%p - a;
    }

    /**
     * Constrain degrees to range 0..360 (for bearings); e.g. -1 => 359, 361 => 1.
     *
     * @private
     * @param {number} degrees
     * @returns degrees within range 0..360.
     */
    public static double wrap360(double degrees) {
        if (0<=degrees && degrees<360) return degrees; // avoid rounding due to arithmetic ops if within range
        // bearing wrapping requires a sawtooth wave function with a vertical offset equal to the
        // amplitude and a corresponding phase shift; this changes the general sawtooth wave function from
        //     f(x) = (2ax/p - p/2) % p - a
        // to
        //     f(x) = (2ax/p) % p
        // where a = amplitude, p = period, % = modulo; however, JavaScript '%' is a remainder operator
        // not a modulo operator - for modulo, replace 'x%n' with '((x%n)+n)%n'
        double x = degrees, a = 180, p = 360;
        return (((2*a*x/p)%p)+p)%p;
    }

    // Extend Number object with methods to convert between degrees & radians
    public static double toRadians(double degrees){
        return degrees * Math.PI / 180;
    };
    public static double toDegrees(double radians){
        return radians * 180 / Math.PI;
    };

}
