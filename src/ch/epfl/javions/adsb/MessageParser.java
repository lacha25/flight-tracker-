package ch.epfl.javions.adsb;
/**
 * RawMessage
 *Transforme les messages ADS-B bruts en messages d'identification, de position, ou de vitesse de vol
 *
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class MessageParser {
    private MessageParser(){}

    /**
     * Retourne l'instance d'AircraftIdentificationMessage, d'AirbornePositionMessage, d'AirborneVelocityMessage,
     * en fonction du code de type du message donné, ou null s'il ne correspond à aucun des trois
     * @param rawMessage, RawMessage, message ADS-B brut
     * @return Message, l'instance d'AircraftIdentificationMessage, d'AirbornePositionMessage, d'AirborneVelocityMessage,
     * en fonction du code de type du message donné, ou null s'il ne correspond à aucun des trois
     */
    public static Message parse(RawMessage rawMessage){
        int typeCode = rawMessage.typeCode();
        return switch (typeCode){
            case 1,2,3,4-> AircraftIdentificationMessage.of(rawMessage);
            case 9,10,11,12,13,14,15,16,17,18,20,21,22 -> AirbornePositionMessage.of(rawMessage);
            case 19 -> AirborneVelocityMessage.of(rawMessage);
            default -> null;
        };
    }
}