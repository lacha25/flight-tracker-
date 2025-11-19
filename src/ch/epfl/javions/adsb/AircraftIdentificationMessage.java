package ch.epfl.javions.adsb;

import ch.epfl.javions.Preconditions;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.Objects;

import static ch.epfl.javions.Bits.extractUInt;

/**
 * Message ADS-B d'identification et de catégorie
 * @param timeStampNs, long, l'horodatage du message en nanosecondes depuis une origine donnée
 * @param icaoAddress, IcaoAdress, l'adresse OACI de l'expéditeur du message
 * @param category, int, la catégorie d'aéronef de l'expéditeur
 * @param callSign, CallSign, l'indicatif de l'expéditeur du message
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public record AircraftIdentificationMessage (long timeStampNs, IcaoAddress icaoAddress, int category,
                                             CallSign callSign) implements Message{
    private final static int SPACEBAR = 32;
    private final static int FIRST_LETTER = 1;
    private final static int LAST_LETTER = 26;
    private final static int FIRST_NUMBER = 48;
    private final static int LAST_NUMBER = 57;
    private final static int CALL_SIGN_SIZE = 8;
    private final static int CALL_SIGN_CHAR_SIZE = 6;
    private final static int TO_ASCII = 64;
    private final static int PARTIAL_CATEGORY_START = 48;
    private final static int PARTIAL_CATEGORY_SIZE = 3;
    private final static int RIGHT_CATEGORY_SIZE = 4;

    /**
     * @throws NullPointerException, Exception, lancée si icaoAddress ou callSign sont nuls
     * @throws IllegalArgumentException, Exception, lancée si timeStampNs est strictement inférieur à 0
     */
    public AircraftIdentificationMessage{
        Objects.requireNonNull(icaoAddress);
        Objects.requireNonNull(callSign);
        Preconditions.checkArgument(timeStampNs>=0);
    }


    /**
     * Le message d'identification correspondant au message brut donné ou null si au minimum un de ses caractères
     * de son indicatif est invalide
     * @param rawMessage, RawMessage, le message brut donné
     * @return AircraftIdentificationMessage, le message d'identification correspondant au message brut donné
     * ou null si au minimum un de ses caractères de son indicatif est invalide
     */
    public static AircraftIdentificationMessage of(RawMessage rawMessage){
        int rightCategory = extractUInt(rawMessage.payload(), PARTIAL_CATEGORY_START, PARTIAL_CATEGORY_SIZE);
        int category = (RawMessage.LENGTH - rawMessage.typeCode()) << RIGHT_CATEGORY_SIZE | rightCategory;
        StringBuilder callSign = new StringBuilder();
        for (int i = CALL_SIGN_SIZE - 1; i >=0 ; --i){
            int ind = extractUInt(rawMessage.payload(), i * CALL_SIGN_CHAR_SIZE, CALL_SIGN_CHAR_SIZE);
            if (!interval(ind))
                return null;
            callSign.append(toChar(ind));
        }
        int lastCharIndex =  callSign.length()-1;
        while (callSign.charAt(lastCharIndex) == ' ') {
            callSign.deleteCharAt(lastCharIndex);
            --lastCharIndex;
        }
        return new AircraftIdentificationMessage(rawMessage.timeStampNs(), rawMessage.icaoAddress(),
                category, new CallSign(callSign.toString()));
    }
    /**
     * Vérifie si un nombre donné appartient à l'intervalle [1;26], [48;57] ou est égal à 32
     * @param number, int, nombre donné
     * @return boolean, true si number, le nombre donné appartient à l'intervalle [1;26], [48;57] ou est égal à 32
     */
    private static boolean interval(int number){
        return (number == SPACEBAR) || (FIRST_LETTER<= number && number <=LAST_LETTER) ||
                (FIRST_NUMBER<= number && number <=LAST_NUMBER);
    }

    /**
     * Transforme un nombre en String
     * @param x, int, nombre donné
     * @return String, une des lettres de l'alphabet respectivement dans l'ordre ordonné si x appartient à [1;26],
     * un chiffre entre 1 et 9 respectivement dans l'ordre croissant si x appartient à [48;57], une String vide si x
     * est égal à 32
     */
    private static String toChar(int x){
        if (x >= FIRST_LETTER && x <= LAST_LETTER)
            return Character.toString((char) (x + TO_ASCII));
        else if (x == SPACEBAR)
            return " ";
        else
            return Character.toString((char) x);
    }
}
