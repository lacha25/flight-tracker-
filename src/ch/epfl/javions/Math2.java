package ch.epfl.javions;
/*
 *  Author:     Mate
 *  Date:       23.02.23
 */


/**
 * Contient des méthodes mathématiques supplémentaires nécessaires dans le projet non offertes par l'API Java
 */
public class Math2 {
    private Math2() {}

    /**
     *
     * Vérifie si une valeur donnée est comprise dans un interval et retourne respectivement la plus petite, grande ou
     * la valeur si celle-ci est comprise dans l'intervalle
     * @param min, int, borne inférieure (<max)
     * @param v, int, valeur à vérifier
     * @param max, int, borne supérieure (>min)
     * @throws IllegalArgumentException, Exception, lancée si min <= max
     * @return int, v si min<v<max et sinon respectivement min, ou max
     */
    public static int clamp(int min, int v, int max) {
        Preconditions.checkArgument(min <= max) ;
        if (v < min) {
            return min;
        } else if (v > max) {
            return max;
        }
        return v;

    }

    /**
     *
     * Calcul la réciproque du sinus hyperbolique
     * @param x, double, Valeur initiale
     * @return double, la réciproque du sinus hyperbolique de x
     */
    public static double asinh(double x){
        return Math.log(x + Math.sqrt(1+x*x));
    }
}