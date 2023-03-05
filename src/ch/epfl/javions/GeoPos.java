package ch.epfl.javions;
/*
 *  Author:     Mate
 *  Date:       23.02.23
 */

import static ch.epfl.javions.Preconditions.checkArgument;

/**
 * Enregistrement représentant les coordonnées géographiques, exprimées en T32 stockée sous forme de int (32 bits)
 */
public record GeoPos(int longitudeT32, int latitudeT32) {
    /**
     *
     * @param longitudeT32, int, attribut privé final, longitude exprimée en T32
     * @param latitudeT32, int, attribut privé final, latitude exprimée en T32
     * @throws IllegalArgumentException, Exception, lancée si la latitude n'est pas comprise entre -2e30 et 2e30 (inclus)
     */
    public GeoPos{
        Preconditions.checkArgument(isValidLatitudeT32(latitudeT32));
    }

    /**
     *
     * Vérifie si la latitude est comprise entre -2e30 et 2e30 (inclus)
     * @param latitudeT32, int, latitude exprimée en T32
     * @return boolean, vrai si la latitude est comprise entre -2e30 et 2e30 (inclus)
     */
    public static boolean isValidLatitudeT32(int latitudeT32){
        return latitudeT32<=Math.pow(2,30) && latitudeT32>=-Math.pow(2,30);
    }

    /**
     *
     * Convertis la latitude en radians
     * @return double, latitude exprimée en radians
     */
    public double latitude(){
        return Units.convertFrom(latitudeT32,Units.Angle.T32);
    }

    /**
     *
     * Convertis la longitude en radians
     * @return double, longitude exprimée en radians
     */
    public double longitude(){
        return Units.convertFrom(longitudeT32,Units.Angle.T32);

    }

    /**
     *
     * Redéfinis la méthode toString
     * @return String, (longitude(exprimée en degrés)°, latitude(exprimée en degrés)°)
     */
    @Override
    public String toString() {
        return "(" + Units.convertTo(longitude(),Units.Angle.DEGREE)+"°, "+ Units.convertTo(latitude(),Units.Angle.DEGREE)+"°)";
    }
}