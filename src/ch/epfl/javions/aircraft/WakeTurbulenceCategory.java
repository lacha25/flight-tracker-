package ch.epfl.javions.aircraft;

/**
 * enumeration des differentes categories de turbulences de sillage
 * UNKNOW correspondant au avion aux turbulences trop faibles ou inconnues
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public enum WakeTurbulenceCategory {
    /**
     *  turbulence de sillage légère
     */
    LIGHT,
    /**
     *  turbulence de sillage moyenne
     */
    MEDIUM,
    /**
     * turbulence de sillage lourdes
     */
    HEAVY,
    /**
     *  turbulence de sillage inconnue ou trop faible
     */
    UNKNOWN,;

    /**
     * @param s string correspondant a un des WakeTurbulenceCategory
     * @return WakeTurbulenceCateory associé au string passé en paramètre
     */
    public static WakeTurbulenceCategory of(String s) {
        return switch(s){

            case"L"->LIGHT;
            case"M"->MEDIUM;
            case"H"->HEAVY;
            default->UNKNOWN;
        };

    }
}
