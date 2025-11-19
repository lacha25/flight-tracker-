package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * verifie si la chaine passée est bien une adresse OACI valide et la stocke dans un attribut
 * lance une illegalArgumentException dans le cas echéant
 * @param string
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public record IcaoAddress(String string) {
    private final static Pattern OACIPattern = Pattern.compile("[0-9A-F]{6}");

    /**
     * @throws IllegalArgumentException dans le cas ou le paramètre n'est pas
     * compris dans l'expression regulière de la description ou est vide
     */
    public IcaoAddress {
        Preconditions.checkArgument(OACIPattern.matcher(string).matches());
    }

}
