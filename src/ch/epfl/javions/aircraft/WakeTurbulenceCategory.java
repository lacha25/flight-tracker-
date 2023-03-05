package ch.epfl.javions.aircraft;

/**
 * enumeration des differentes categories de turbulences de sillage
 * UNKNOW correspondant au avion aux turbulences trop faibles ou inconnues
 */
public enum WakeTurbulenceCategory {
    LIGHT,MEDIUM,HEAVY,UNKNOWN,;

    /**
     * @param s string correspondant a un des WakeTurbulenceCategory
     * @return WakeTurbulenceCateory associé au string passé en paramètre
     */
    public static WakeTurbulenceCategory of(String s) {

        if (s.equals("L")) {
            return LIGHT;
        }
        if(s.equals("M")){
            return MEDIUM;
        }
        if(s.equals("H"))
        {
            return HEAVY;
        }
        return UNKNOWN;
    }
}
