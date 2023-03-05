package ch.epfl.javions.adsb;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * verifie si la chaine passée est bien un indicatif valide pour un aéronef et la stocke dans un attribut
 * lance une illegalArgumentException dans le cas echéant
 * @param string chaine de caractère correspondant à l'indicatif de l'aéronef
 *   @throws IllegalArgumentException dans le cas ou le paramètre n'est pas
 *    compris dans l'expression regulière de la description ou est vide
 *  */
public record CallSign(String string ) {
        private final static Pattern CallSignPattern = Pattern.compile("[A-Z0-9 ]{0,8}");
        public CallSign{
            Preconditions.checkArgument(CallSignPattern.matcher(string).matches());
        }


}
