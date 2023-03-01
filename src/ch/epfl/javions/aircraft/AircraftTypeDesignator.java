package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;
/**
 * verifie si la chaine passée est bien un indicateur de type valide et la stocke dans un attribut
 * lance une illegalArgumentException dans le cas echéant
 * @param string
 *
 */
public record AircraftTypeDesignator(String string) {
    private final static Pattern DesignatorPattern = Pattern.compile("[A-Z0-9]{2,4}");
    public AircraftTypeDesignator{
        Preconditions.checkArgument(DesignatorPattern.matcher(string).matches() || string.isEmpty());
    }

}
