package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;
/**
 * verifie si la chaine passée est bien une immatriculation valide et la stocke dans un attribut
 * lance une illegalArgumentException dans le cas echéant
 * @param string chaine de caractère correspondant à l'immatriculation
 ** @throws IllegalArgumentException dans le cas ou le paramètre n'est pas
 *  compris dans l'expression regulière de la description ou vide
 *  */

public record AircraftRegistration(String string) {
    private final static Pattern ImmatriculationPattern = Pattern.compile("[A-Z0-9 .?/_+-]+");
    public AircraftRegistration{
        Preconditions.checkArgument(ImmatriculationPattern.matcher(string).matches()  );
    }
}
