package ch.epfl.javions;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import static ch.epfl.javions.Preconditions.checkArgument;

public record GeoPos(int longitudeT32, int latitudeT32) {
    public GeoPos{
        checkArgument(isValidLatitudeT32(latitudeT32));
    }
    public static boolean isValidLatitudeT32(int latitudeT32){
        return (latitudeT32<=Math.pow(2,30) && latitudeT32>=-Math.pow(2,30));
    }
    public double latitude(){
        return Units.convertFrom(latitudeT32,Units.Angle.T32);
    }
    public double longitude(){
        return Units.convertFrom(longitudeT32,Units.Angle.T32);

    }
    public String toString() {
        return "(" + Units.convertTo(longitude(),Units.Angle.DEGREE)+"°, "+ Units.convertTo(latitude(),Units.Angle.DEGREE)+"°)";
    }
}
