package ch.epfl.javions.adsb;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

/**
 * verifie si la chaine passée est bien un indicatif valide pour un aéronef et la stocke dans un attribut
 * lance une illegalArgumentException dans le cas echéant
 * @param string
 *
 */
public record CallSign(String string ) {
        private final static Pattern CallSignPattern = Pattern.compile("[A-Z0-9 ]{0,8}");
        public CallSign{
            Preconditions.checkArgument(CallSignPattern.matcher(string).matches());
        }


}
