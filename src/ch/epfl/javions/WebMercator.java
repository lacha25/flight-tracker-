package ch.epfl.javions;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

public class WebMercator {
    private WebMercator(){
    }
    public static double x(int zoomLevel, double longitude){
        return Math.scalb(Units.convertTo(longitude,Units.Angle.TURN)+0.5,zoomLevel+8);
    }
    public static double y(int zoomLevel, double latitude){
        return Math.scalb(-Units.convertTo(Math2.asinh(Math.tan(latitude)),Units.Angle.TURN)+0.5,zoomLevel+8);
    }
}
