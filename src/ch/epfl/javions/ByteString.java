package ch.epfl.javions;

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Objects;


/**
 * Chaîne d'octets immuables interprétées de manière non signée
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class ByteString {
    private final byte[] byteTab;
    private static final HexFormat hf = HexFormat.of().withUpperCase();

    /**
     * Clone un tableau de bits et le stocke dans l'attribut privé byteTab
     * @param bytes, byte[], tableau de bits à cloner
     */
    public ByteString(byte[] bytes){
        byteTab=bytes.clone();
    }

    /**
     * Transforme une représentation en hexadécmiale d'une chaîne d'octets en chaîne d'octets
     * @param hexString, String, représentation en hexadécimale d'une chaîne d'octets
     * @throws IllegalArgumentException, Exception, lancée si la chaîne n'est pas de longueur paire
     * @throws NumberFormatException, Exception, lancée si la représentation en hexadécimale contient un caractère
     * qui n'est pas un chiffre hexadécimal
     * @return ByteString, chaîne d'octets à partir de sa représentation en hexadécimale hexString
     */
    public static ByteString ofHexadecimalString(String hexString){
        byte[] bytes=hf.parseHex(hexString);
        return new ByteString(bytes);
    }

    /**
     * @return int, nombre d'octets de la chaîne
     */
    public int size(){
        return byteTab.length;
    }

    /**
     * Extrait l'octet à un index donné de byteTab et l'interprète en non signé
     * @param index, int, index du bit à extraire
     * @throws IndexOutOfBoundsException, Exception, lancée si l'index dans le tableau est invalide
     * @return, int, octet interprété en non signé à l'index donné de byteTab
     */
    public int byteAt(int index){
        return Byte.toUnsignedInt(byteTab[index]);
    }

    /**
     * Extrait les octets compris entre deux entrées du tableau byteTab, sous la forme d'une valeur de type long
     * @param fromIndex, int, index de départ inclus, poids fort
     * @param toIndex, int, index de fin exclu, poids faible
     * @throws IndexOutOfBoundsException, Exception, lancée si la plage entre fromIndex et toIndex n'est pas comprise
     * entre 0 et la chaîne d'octets (stockée dans byteTab)
     * @throws IllegalArgumentException, Exception, lancée si la différence entre toIndex et fromIndex est supérieure
     * ou égale au nombre d'octets contenus dans une valeur de type long
     * @return long, octets compris entre fromIndex (inclus) et toIndex (exclus, poids faible) dans byteTab
     */
    public long bytesInRange(int fromIndex, int toIndex){
        long number=0;
        Preconditions.checkArgument((toIndex-fromIndex)<Long.BYTES);
        Objects.checkFromToIndex(fromIndex,toIndex,size());
        for (int i =fromIndex;i<toIndex;++i){
            int octet= byteAt(i);
            number=number<<Byte.SIZE | octet;
        }
        return number;
    }

    /**
     * Redéfinis la méthode equals d'Object, retourne vrai si et seulement si l'objet passé en paramètre est un tableau
     * équivalent à byteTab, c'est-à-dire qu'il contient le même nombre d'éléments
     * et que chaque paire d'élément est équivalente
     * @param object, Object, objet à comparer avec byteTab
     * @return boolean, vrai si la valeur passée en paramètre est une instance de ByteString et ses octets
     * sont similaires à ceux du récepteur
     */
    @Override
    public boolean equals(Object object) {
        return (object instanceof ByteString that) && Arrays.equals(that.byteTab, byteTab);

    }

    /**
     * @return int, valeur de la méthode hashCode provenant d'Arrays prenant en paramètre les octets (byteTab)
     */
    @Override
    public int hashCode(){
        return Arrays.hashCode(byteTab);
    }

    /**
     * @return String, représentation en hexadécimale des octets (un caractère = un octet)
     */
    @Override
    public String toString() {
        return hf.formatHex(byteTab);
    }
}

