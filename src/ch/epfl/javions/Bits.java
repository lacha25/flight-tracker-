package ch.epfl.javions;
/*
 *  Author:     Mate
 *  Date:       24.01.23
 */

import java.util.Objects;

/**
 * Rassemble les méthodes nécessaires pour extraire un sous-ensemble de 64 bits, stocké sous forme d'un long
 */
public class Bits {
    private Bits(){}

    /**
     *
     * Extrait du vecteur de 64 bits un vecteur (interprété comme une valeur non signée) d'une longueur donnée de bits
     * à un index de départ donné
     * @param value, long, Vecteur de 64 bits
     * @param start, int, Index de départ pour l'extraction du nouveau vecteur de bits
     * @param size, int, Taille du nouveau vecteur de bits
     * @throws IllegalArgumentException, Exception, lancée si size n'est pas strictement supérieure à 0 et
     * strictement inférieur à 32
     * @throws IndexOutOfBoundsException, Exception, lancée si la plage de start et size n'est pas comprise entre
     * 0 inclus et 64 exclu
     * @return int, Plage de size bits extrait de value à l'index de départ start et interprété comme une valeur non signée
     */
    public static int extractUInt(long value, int start, int size){
        Preconditions.checkArgument (!(size<=0 || size>=32));
        Objects.checkFromIndexSize(start,size,64);
        return (int)(((1 << size) - 1 ) & (value >> start ));
    }

    /**
     *
     * Vérifie et retourne vrai si le bit à un index donné d'un vecteur de 64 bits donné vaut 1
     * @param value, long, Vecteur de 64 bits
     * @param index, int, Index de la position du bit à comparer dans value
     * @throws IndexOutOfBoundsException, Exception, lancée si le bit n'est pas compris entre 0 inclus et 64 exclu
     * @return boolean, Vrai si et seulement si le bit de value d'index est égal à 1
     */
    public static boolean testBit(long value, int index){
        Objects.checkIndex(index,64);
        return (value & (1L << index)) !=0;
    }
}