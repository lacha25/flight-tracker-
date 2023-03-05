package ch.epfl.javions;
/*
 *  Author:     Mate
 *  Date:       23.02.23
 */

/**
 * Contient les méthodes nécessaires afin de pouvoir projeter des coordonnées géographiques en tenant compte de la
 * projection Web Mercator
 */
public class WebMercator {
    private WebMercator(){}

    /**
     *
     * Projette la coordonnée x en utilisant les formules de projection Web Mercator en fonction du niveau de zoom donné
     * @param zoomLevel, int, niveau de zoom
     * @param longitude, double, longitude
     * @return double, coordonnée x projetée en fonction du niveau de zoom
     */
    public static double x(int zoomLevel, double longitude){
        return Math.scalb(Units.convertTo(longitude,Units.Angle.TURN)+0.5, zoomLevel+8);
    }

    /**
     *
     * Projette la coordonnée y en utilisant les formules de projection Web Mercator en fonction du niveau de zoom donné
     * @param zoomLevel, int, niveau de zoom
     * @param latitude, double, longitude
     * @return double, coordonnée y projetée en fonction du niveau de zoom
     */
    public static double y(int zoomLevel, double latitude){
        return Math.scalb(-Units.convertTo(Math2.asinh(Math.tan(latitude)), Units.Angle.TURN)+0.5, zoomLevel+8);
    }
}
