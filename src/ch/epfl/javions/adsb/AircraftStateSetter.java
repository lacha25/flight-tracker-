package ch.epfl.javions.adsb;
import ch.epfl.javions.GeoPos;

/**
 * Interface représentant l'état modifiable d'un aéronef
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public interface AircraftStateSetter {
    /**
     * Définit l'horodatage du dernier message reçu de l'aéronef à la valeur donnée
     * @param timeStampNs, long, l'horodatage du message en nanosecondes depuis une origine donnée
     */
      void setLastMessageTimeStampNs(long timeStampNs);

    /**
     * Définit la catégorie de l'aéronef à la valeur donnée
     * @param category, int, la catégorie de l'aéronef
     */
      void setCategory(int category);

    /**
     * Définit l'indicatif d'appel de l'aéronef à la valeur donnée
     * @param callSign, CallSign, l'indicatif de l'aéronef
     */
      void setCallSign(CallSign callSign);

    /**
     * Définit la position de l'aéronef à la valeur donnée
     * @param position, GeoPos, la position de l'aéronef
     */
     void setPosition(GeoPos position);

    /**
     * Définit l'altitude de l'aéronef à la valeur donnée
     * @param altitude, double, l'altitude de l'aéronnef
     */
     void setAltitude(double altitude);

    /**
     * Définit la vitesse de l'aéronef à la valeur donnée
     * @param velocity, double, la vitesse de l'aéronef
     */
     void setVelocity(double velocity);

    /**
     * Définit la direction de l'aéronef à la valeur donnée
     * @param trackOrHeading, double, la direction de l'aéronef
     */
     void setTrackOrHeading(double trackOrHeading);
}