package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;
/**
 * verifie si la chaine passée est bien une immatriculation valide et la stocke dans un attribut
 * lance une illegalArgumentException dans le cas echéant
 * @param string
 *
 */
public record AircraftRegistration(String string) {
    private final static Pattern ImmatriculationPattern = Pattern.compile("[A-Z0-9 .?/_+-]+");
    public AircraftRegistration{
        Preconditions.checkArgument(!string.isEmpty());
        Preconditions.checkArgument(ImmatriculationPattern.matcher(string).matches());
    }
}
