package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * verifie si la chaine passée est bien une adresse OACI valide et la stocke dans un attribut
 * lance une illegalArgumentException dans le cas echéant
 * @param string
 * @throws IllegalArgumentException dans le cas ou le paramètre n'est pas
 * compris dans l'expression regulière de la description ou est vide
 *
 */
public record IcaoAddress(String string) {
    private final static Pattern OACIPattern = Pattern.compile("[0-9A-F]{6}");
    public IcaoAddress {
        Preconditions.checkArgument(OACIPattern.matcher(string).matches());
    }

}
