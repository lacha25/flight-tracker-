package ch.epfl.javions.adsb;
import ch.epfl.javions.aircraft.IcaoAddress;

/**
 * Interface représentant un message ADS-B qui a été analysé
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public interface Message {
    /**
     * Renvoie l'horodatage du message en nanosecondes
     * @return long, l'horodatage du message en nanosecondes depuis une origine donnée
     */
     long timeStampNs();

    /**
     * Renvoie l'adresse OACI de l'expéditeur du message
     * @return IcaoAdress, l'adresse OACI de l'expéditeur du message
     */
     IcaoAddress icaoAddress();
}