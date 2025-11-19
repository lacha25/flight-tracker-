package ch.epfl.javions.adsb;

import ch.epfl.javions.Bits;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.Objects;

import static ch.epfl.javions.Bits.extractUInt;

/**
 *
 * @param timeStampNs, long, l'horodatage du message en nanosecondes depuis une origine donnée
 * @param icaoAddress, IcaoAdress, l'adresse OACI de l'expéditeur du message
 * @param altitude, double, l'altitude de l'aéronef au moment de l'envoie du message
 * @param parity, int, la parité du message
 * @param x, double, la longitude locale et normalisée
 * @param y, double, la latitude locale et normalisée
 * AirbornePositionMessage
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public record AirbornePositionMessage
        (long timeStampNs, IcaoAddress icaoAddress, double altitude, int parity, double x, double y) implements Message{
    private final static double NORMALIZER = Math.scalb(1, 17);
    private final static int[] BITS_IN_ORDER = {4,2,0,10,8,6,5,3,1,11,9,7};
    private final static int BASE_ALTITUDE_Q_IS_1 = 1000;
    private final static int BASE_ALTITUDE_Q_IS_0 = 1300;
    private final static int INVALID_ALTITUDE_1 = 5;
    private final static int INVALID_ALTITUDE_2 = 6;
    private final static int INVALID_ALTITUDE_3 = 0;
    private final static int LON_CPR_START = 0;
    private final static int LON_CPR_SIZE = 17;
    //car la longitude et la latitude se suivent dans le payload
    private final static int LAT_CPR_START = LON_CPR_SIZE;
    private final static int LAT_CPR_SIZE = LON_CPR_SIZE;
    private final static int FORMAT_START = 34;
    private final static int FORMAT_SIZE = 1;
    private final static int ALT_START = 36;
    private final static int ALT_SIZE = 12;
    private final static int Q_INDEX = 4;
    //lorsque Q est égal à 0
    private final static int LEFT_ALT_START = 3;
    private final static int LEFT_ALT_SIZE = ALT_SIZE-LEFT_ALT_START;
    private final static int RIGHT_ALT_START = 0;
    private final static int RIGHT_ALT_SIZE = LEFT_ALT_START-RIGHT_ALT_START;
    /**
     * @throws NullPointerException, Exception, lancée si icaoAdress est nul
     * @throws IllegalArgumentException, Exception, lancée si timeStampNs est strictement inférieur à 0, ou si parity
     * n'est pas égal à 0 ou 1, ou si x et y ne sont pas compris entre [0;1[
     */
    public AirbornePositionMessage{
        Objects.requireNonNull(icaoAddress);
        Preconditions.checkArgument(timeStampNs>=0);
        Preconditions.checkArgument(parity == 0 || parity == 1);
        Preconditions.checkArgument(0<=x && x<1 && 0<=y && y<1);
    }

    /**
     * Le message de positionnement en vol correspondant au message brut donné ou null si l'altitude donnée est invalide
     * @param rawMessage, RawMessage, le message brut donné
     * @return AirbornePositionMessage, le message de positionnement en vol correspondant au message brut donné
     * ou null si l'altitude donnée est invalide
     */
    public static AirbornePositionMessage of(RawMessage rawMessage){
        double altitude = altitude(rawMessage);
        if (Double.isNaN(altitude))
            return null;
        double normalizedLongitude = Bits.extractUInt(rawMessage.payload(), LON_CPR_START, LON_CPR_SIZE) / NORMALIZER;
        double normalizedLatitude = Bits.extractUInt(rawMessage.payload(), LAT_CPR_START, LAT_CPR_SIZE) / NORMALIZER;
        return new AirbornePositionMessage(rawMessage.timeStampNs(), rawMessage.icaoAddress(),
                altitude,extractUInt(rawMessage.payload(),FORMAT_START,FORMAT_SIZE),
                normalizedLongitude, normalizedLatitude);
    }

    /**
     * Retourne l'altitude du message brut donné ou Double.NaN si celle-ci est invalide
     * @param message, RawMessage, le message brut donné
     * @return double, l'altitude du message brut donné ou Double.NaN si celle-ci est invalide
     */
    private static double altitude(RawMessage message){
        long altNonDecoded = extractUInt(message.payload(),ALT_START,ALT_SIZE);
        double alt;
        if (Bits.testBit(altNonDecoded, Q_INDEX)){
            //on multiplie par 25 l'altitude à laquelle on a enlevé le bit Q, à l'index 4
            alt = Units.convertFrom(-BASE_ALTITUDE_Q_IS_1 + 25*(extractUInt(altNonDecoded,Q_INDEX+1,7)
                    << Q_INDEX | extractUInt(altNonDecoded, 0,Q_INDEX)), Units.Length.FOOT);
        }
        else {
            altNonDecoded = altQIs0(altNonDecoded);
            int leftAlt = fromGray(extractUInt(altNonDecoded, LEFT_ALT_START,LEFT_ALT_SIZE), LEFT_ALT_SIZE);
            int rightAlt = fromGray(extractUInt(altNonDecoded, RIGHT_ALT_START, RIGHT_ALT_SIZE), RIGHT_ALT_SIZE);
            if(rightAlt == INVALID_ALTITUDE_1 || leftAlt == INVALID_ALTITUDE_2 || leftAlt == INVALID_ALTITUDE_3)
                return Double.NaN;
            if(rightAlt == 7)
                rightAlt = 5;
            //si la partie gauche est impaire alors elle est reflétée 6-sa valeur
            if(leftAlt % 2 == 1)
                rightAlt = 6 - rightAlt;
            alt = Units.convertFrom(-BASE_ALTITUDE_Q_IS_0 + rightAlt*100 + leftAlt*500, Units.Length.FOOT);
        }
        return alt;
    }

    /**
     * Retourne l'altitude démélée si le bit q est égal à 0
     * @param value, long, l'altitude non décodée
     * @return int, l'altitude démélée
     */
    private static int altQIs0(long value) {
        int altDemelee = 0;
        for (int j : BITS_IN_ORDER) {
            altDemelee = altDemelee << 1;
            altDemelee |= extractUInt(value, j, 1);
        }
        return altDemelee;
    }

    /**
     * Décode une valeur codée à l'aide de la représentation de Gray
     * @param value, int, valeur à décoder
     * @param i, int, nombre i de bits de value
     * @return int, la valeur, value, décodée
     */
    public static int fromGray(int value, int i){
        int result = 0;
        for (int j = 0; j<i ; ++j){
            result ^= (value >> j);
        }
        return result;
    }
}
