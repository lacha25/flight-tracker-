package ch.epfl.javions.aircraft;

import java.util.Objects;

/**
 * collecte les données d'un aéronef et verifie que celle-ci ne sont pas nulles
 * @param registration immatriculation
 * @param typeDesignator indicateur de type de l'aéronef
 * @param model model de l'aeronef en String
 * @param description description de l'aéronef
 * @param wakeTurbulenceCategory type de turbulences
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */

public record AircraftData(AircraftRegistration registration, AircraftTypeDesignator typeDesignator, String model,
                           AircraftDescription description, WakeTurbulenceCategory wakeTurbulenceCategory) {
    /**
     * @throws NullPointerException dans le cas où un des paramètres est nul
     */
    public AircraftData{
        Objects.requireNonNull(registration);
        Objects.requireNonNull(typeDesignator);
        Objects.requireNonNull(model);
        Objects.requireNonNull(description);
        Objects.requireNonNull(wakeTurbulenceCategory);
    }
}
