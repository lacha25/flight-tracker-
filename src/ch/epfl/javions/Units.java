package ch.epfl.javions;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import static ch.epfl.javions.Units.Length.NAUTICAL_MILE;
import static ch.epfl.javions.Units.Time.HOUR;

public final class Units {
    private Units(){}
    public static final double CENTI=1e-2;
    public static final double KILO=1e3;

    public static class Angle{
        private Angle(){}
        public static final double RADIAN=1;
        public static final double TURN=2*Math.PI*RADIAN;
        public static final double DEGREE=TURN/360;
        public static final double T32=1/Math.scalb(1/TURN,32);
    }
    public static class Length{
        private Length(){}
        public static final double METER=1;
        public static final double CENTIMETER=CENTI*METER;

        public static final double INCH=2.54*CENTIMETER;
        public static final double FOOT=12*INCH;
        public static final double KILOMETER=KILO*METER;
        public static final double NAUTICAL_MILE=1852*METER;

    }
    public static class Time{
        private Time(){}
        public static final double SECOND=1;
        public static final double MINUTE=SECOND*60;
        public static final double HOUR=MINUTE*60;

    }
    public static class Speed{
        private Speed(){}
        public static final double KNOT=NAUTICAL_MILE/HOUR;
        public static final double KILOMETER_PER_HOUR=Length.KILOMETER/HOUR;

    }
    public static double convert(double value, double fromUnit, double toUnit){
        return value*(fromUnit/toUnit);

    }
    public static double convertFrom(double value, double fromUnit){
        return value*fromUnit;
    }
    public static double convertTo(double value, double toUnit){
        return value/toUnit;
    }
}
