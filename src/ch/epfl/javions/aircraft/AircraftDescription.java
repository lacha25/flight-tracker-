package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;
/**
 * verifie si la chaine passée est bien une Description valide et la stocke dans un attribut
 * lance une illegalArgumentException dans le cas echéant
 * @param string
 *
 */
public record AircraftDescription(String string) {
    private final static Pattern DescriptionPattern = Pattern.compile("[ABDGHLPRSTV-][0123468][EJPT-]");
    public AircraftDescription{
        Preconditions.checkArgument(DescriptionPattern.matcher(string).matches() || string.isEmpty());
    }
}
