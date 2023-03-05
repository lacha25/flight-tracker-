package ch.epfl.javions;
import static java.lang.Math.*;
/*
 *  Author:     Mate
 *  Date:       21.02.23
 */

/**
 * Contient toutes les unités utilisées dans le projet, ainsi que les méthodes de conversion d'unités
 * Les unités du SI sont les premières dans chaque classe, et sont initialisées à 1
 */
public final class Units {
    private Units(){}
    public final static double KILO = 1e3;
    public final static double CENTI = 1e-2;

    /**
     * Unités des angles
     * REFERENCE: Radian
     */
    public static class Angle {
        private Angle(){}
        public final static double RADIAN = 1;
        public final static double TURN = 2*PI*RADIAN;
        public final static double DEGREE = TURN/360;
        public final static double T32 = TURN/Math.scalb(1,32);
    }

    /**
     * Unité de longueur
     * REFERENCE: Mètre
     */
    public static class Length {
        private Length(){}
        public final static double METER = 1;
        public final static double CENTIMETER = CENTI*METER;
        public final static double KILOMETER = KILO*METER;
        public final static double INCH = 2.54*CENTIMETER;
        public final static double FOOT = 12*INCH;
        public final static double NAUTICAL_MILE = 1852*METER;
    }

    /**
     * Unité de temps
     * REFERENCE: Seconde
     */
    public static class Time {
        private Time(){}
        public final static double SECOND = 1;
        public final static double MINUTE = SECOND*60;
        public final static double HOUR = MINUTE*60;
    }

    /**
     * Unité de vitesse
     * REFERENCE: Kilomètre, Heure, Nautical Mile
     */
    public static class Speed {
        private Speed(){}
        public final static double KNOT = Length.NAUTICAL_MILE/Time.HOUR;
        public final static double KILOMETER_PER_HOUR = Length.KILOMETER/Time.HOUR;
    }

    /**
     *
     * Convertis une valeur exprimée dans une unité quelconque dans une unité souhaitée
     * @param value, double, Valeur à convertir
     * @param fromUnit, double, Unité de la valeur initiale
     * @param toUnit, double, Unité de la valeur finale
     * @return double, Valeur exprimée dans l'unité toUnit
     */
    public static double convert(double value, double fromUnit, double toUnit){
        return value*(fromUnit/toUnit);
    }

    /**
     *
     * Convertis une valeur exprimée dans une unité quelconque dans son unité associée du SI
     * @param value, double, Valeur à convertir
     * @param fromUnit, double, Unité de la valeur initiale
     * @return double, Valeur exprimée dans l'unité du SI associé à fromUnit
     */
    public static double convertFrom(double value, double fromUnit){
        return value*fromUnit;
    }

    /**
     *
     * Convertis une valeur exprimée dans une unité du SI dans une unité souhaitée
     * @param value, double, Valeur à convertir exprimée dans une unité du SI
     * @param toUnit, double, Unité de la valeur finale
     * @return double, Valeur exprimée dans l'unité toUnit
     */
    public static double convertTo(double value, double toUnit){
        return value/toUnit;
    }
}