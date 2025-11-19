package ch.epfl.javions.aircraft;

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;
/**
 * Description d'un aéronef
 * verifie si la chaine passée est bien une Description valide et la stocke dans un attribut
 * @param string string chaine de caractère correspondant à la description , peut etre vide
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public record AircraftDescription(String string) {
    private final static Pattern DescriptionPattern = Pattern.compile("[ABDGHLPRSTV-][0123468][EJPT-]");
    /**
     * @throws IllegalArgumentException dans le cas ou le paramètre n'est pas compris
     * dans l'expression regulière de la description d'un aeronef
     */
    public AircraftDescription{
        Preconditions.checkArgument(DescriptionPattern.matcher(string).matches() || string.isEmpty());
    }
}
