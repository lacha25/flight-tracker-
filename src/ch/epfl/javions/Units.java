package ch.epfl.javions;
import static java.lang.Math.*;
/**
 * Contient toutes les unités utilisées dans le projet, ainsi que les méthodes de conversion d'unités
 * Les unités du SI sont les premières dans chaque classe, et sont initialisées à 1
 *
 * Classe non instanciable
 *
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class Units {
    private Units(){}
    /**
     * Constante pour le préfixe kilo (10^3).
     */
    public final static double KILO = 1e3;

    /**
     * Constante pour le préfixe centi (10^-2).
     */
    public final static double CENTI = 1e-2;

    /**
     * Unités des angles.
     */
    public static class Angle {
        private Angle(){} // Constructeur privé pour empêcher l'instanciation de la classe

        /**
         * Unité de référence, le radian.
         */
        public final static double RADIAN = 1;

        /**
         * Un tour complet en radians.
         */
        public final static double TURN = 2 * Math.PI * RADIAN;

        /**
         * Un degré en radians.
         */
        public final static double DEGREE = TURN / 360;

        /**
         * 2^-32 tours en radians.
         */
        public final static double T32 = 1 / Math.scalb(1 / TURN, 32);
    }

    /**
     * Unités de longueur.
     */
    public static class Length {
        private Length(){} // Constructeur privé pour empêcher l'instanciation de la classe

        /**
         * Unité de référence, le mètre.
         */
        public final static double METER = 1;

        /**
         * Le centimètre.
         */
        public final static double CENTIMETER = CENTI * METER;

        /**
         * Le kilomètre.
         */
        public final static double KILOMETER = KILO * METER;

        /**
         * Le pouce (inch).
         */
        public final static double INCH = 2.54 * CENTIMETER;

        /**
         * Le pied (foot).
         */
        public final static double FOOT = 12 * INCH;

        /**
         * Le mille marin.
         */
        public final static double NAUTICAL_MILE = 1852 * METER;
    }

    /**
     * Unités de temps.
     */
    public static class Time {
        private Time(){} // Constructeur privé pour empêcher l'instanciation de la classe

        /**
         * Unité de référence, la seconde.
         */
        public final static double SECOND = 1;

        /**
         * La minute.
         */
        public final static double MINUTE = SECOND * 60;

        /**
         * L'heure.
         */
        public final static double HOUR = MINUTE * 60;
    }

    /**
     * Unités de vitesse.
     */
    public static class Speed {
        private Speed(){} // Constructeur privé pour empêcher l'instanciation de la classe

        /**
         * La vitesse en nœuds (milles marins par heure).
         */
        public final static double KNOT = Length.NAUTICAL_MILE / Time.HOUR;

        /**
         * La vitesse en kilomètres par heure.
         */
        public final static double KILOMETER_PER_HOUR = Length.KILOMETER / Time.HOUR;
    }


    /**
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
     * Convertis une valeur exprimée dans une unité quelconque dans son unité associée du SI
     * @param value, double, Valeur à convertir
     * @param fromUnit, double, Unité de la valeur initiale
     * @return double, Valeur exprimée dans l'unité du SI associé à fromUnit
     */
    public static double convertFrom(double value, double fromUnit){
        return value*fromUnit;
    }

    /**
     * Convertis une valeur exprimée dans une unité du SI dans une unité souhaitée
     * @param value, double, Valeur à convertir exprimée dans une unité du SI
     * @param toUnit, double, Unité de la valeur finale
     * @return double, Valeur exprimée dans l'unité toUnit
     */
    public static double convertTo(double value, double toUnit){
        return value/toUnit;
    }
}
