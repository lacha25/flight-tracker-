package ch.epfl.javions;


/**
 * Offre des méthodes vérifiant des conditions et lançant des exceptions si celles-ci ne sont pas respectée
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class Preconditions {
    private Preconditions(){}

    /**
     * Vérifie une condition et lance une exception si celle-ci n'est pas respectée
     * @param shouldBeTrue, boolean, condition à vérifier, doit être vrai
     * @throws IllegalArgumentException, Exception, lancée si shouldBeTrue n'est pas vrai
     */
    public static void checkArgument(boolean shouldBeTrue){
        if(!shouldBeTrue)
            throw new IllegalArgumentException();
    }
}