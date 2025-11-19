package ch.epfl.javions.adsb;

import ch.epfl.javions.Bits;
import ch.epfl.javions.ByteString;
import ch.epfl.javions.Crc24;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.aircraft.IcaoAddress;
import java.util.HexFormat;

/**
 * @param timeStampNs, long, l'horodatage du message en nanosecondes depuis une origine donnée
 * @param bytes, ByteString, les octets du message
 * RawMessage
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public record RawMessage(long timeStampNs, ByteString bytes) {
    /**
     * La longueur en octet des messages ADS-B
     */
    public final static int LENGTH = 14;
    private final static int DF_START = 3;
    private final static int DF_SIZE = 5;
    private final static int TYPE_CODE_SIZE = 5;
    private final static int TYPE_CODE_START = 51;
    private final static int ICAO_SIZE = 6;
    private final static int ICAO_START_INDEX = 1;
    // end index + 1 car la méthode bytesInRange a comme second paramètre une valeur exclue
    private final static int ICAO_END_INDEX = 4;
    private final static int PAYLOAD_START_INDEX = ICAO_END_INDEX;
    private final static int PAYLOAD_END_INDEX = 11;
    private final static Crc24 crc = new Crc24(Crc24.GENERATOR);
    private final static HexFormat HF = HexFormat.of().withUpperCase();

    /**
     * @throws IllegalArgumentException, Exception, lancée si l'horodatage est strictement négatif
     * ou si la chaîne d'octets ne contient pas LENGTH octets
     */
    public RawMessage{
        Preconditions.checkArgument(timeStampNs>=0 && bytes.size() == LENGTH);
    }

    /**
     * Retourne le message ADS-B brut avec l'horodatage et les octets donnés, ou null si le CRC24 des octets ne vaut pas 0
     * @param timeStampNs long, l'horodatage du message en nanosecondes depuis une origine donnée
     * @param bytes byte[], les octets du message
     * @return RawMessage, le message ADS-B brut avec l'horodatage et les octets donnés,
     * ou null si le CRC24 des octets ne vaut pas 0
     */
    public static RawMessage of(long timeStampNs, byte[] bytes){
        return crc.crc(bytes) != 0?null:new RawMessage(timeStampNs, new ByteString(bytes));

    }

    /**
     * Retourne la taille d'un message dont le premier octet est celui donné,
     * et qui vaut LENGTH si l'attribut DF contenu dans ce premier octet vaut 17 et 0 sinon
     * @param byte0, byte, le premier octet du message
     * @return int, la taille d'un message dont le premier octet est celui donné,
     * et qui vaut LENGTH si l'attribut DF contenu dans ce premier octet vaut 17 et 0 sinon
     */
    public static int size(byte byte0){
        int df = Bits.extractUInt(byte0, DF_START,DF_SIZE);
        return (df == 17) ? LENGTH : 0;
    }

    /**
     * Retourne le code de type de l'attribut ME passé en argument
     * @param payload, long, la charge utile du message
     * @return int, le code de type de l'attribut ME passé en argument
     */
    public static int typeCode(long payload){
        return Bits.extractUInt(payload, TYPE_CODE_START, TYPE_CODE_SIZE);
    }

    /**
     * Retourne le format du message, l'attribut DF stocké dans son premier octet
     * @return int, le format du message, l'attribut DF stocké dans son premier octet
     */
    public int downLinkFormat(){
        return Bits.extractUInt(bytes.byteAt(0), DF_START,DF_SIZE);
    }

    /**
     * Retourne l'adresse OACI de l'expéditeur du message
     * @return IcaoAddress, l'adresse OACI de l'expéditeur du message
     */
   public IcaoAddress icaoAddress(){
        return new IcaoAddress(HF.toHexDigits(bytes.bytesInRange(ICAO_START_INDEX, ICAO_END_INDEX),ICAO_SIZE));
    }

    /**
     * Retourne l'attribut ME du message, sa charge utile
     * @return long, l'attribut ME du message, sa charge utile
     */
    public long payload(){
        return bytes.bytesInRange(PAYLOAD_START_INDEX,PAYLOAD_END_INDEX);
    }

    /**
     * Retourne le code de type du message, les cinq bits de poids le plus fort de son attribut ME
     * @return int, le code de type du message, les cinq bits de poids le plus fort de son attribut ME
     */
    public int typeCode(){
        return typeCode(payload());
    }
}
