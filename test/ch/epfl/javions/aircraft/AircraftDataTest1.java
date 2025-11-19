package ch.epfl.javions.aircraft;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class AircraftDataTest1 {

    @Test
    void testConstructorWithNonNullArguments() {
        AircraftRegistration registration = new AircraftRegistration("HB-JDC");
        AircraftTypeDesignator typeDesignator = new AircraftTypeDesignator("A20N");
        String model = "Airbus A320";
        AircraftDescription description = new AircraftDescription("L2J");
        WakeTurbulenceCategory wakeTurbulenceCategory = WakeTurbulenceCategory.MEDIUM;

        Assertions.assertDoesNotThrow(() -> new AircraftData(registration, typeDesignator, model, description, wakeTurbulenceCategory));
    }

    @Test
    void testConstructorWithNullArguments() {
        AircraftRegistration registration = new AircraftRegistration("HB-JDC");
        AircraftTypeDesignator typeDesignator = new AircraftTypeDesignator("A20N");
        String model = "Airbus A320";
        AircraftDescription description = new AircraftDescription("L2J");
        WakeTurbulenceCategory wakeTurbulenceCategory = WakeTurbulenceCategory.MEDIUM;

        Assertions.assertThrows(NullPointerException.class, () -> new AircraftData(null, typeDesignator, model, description, wakeTurbulenceCategory));
        Assertions.assertThrows(NullPointerException.class, () -> new AircraftData(registration, null, model, description, wakeTurbulenceCategory));
        Assertions.assertThrows(NullPointerException.class, () -> new AircraftData(registration, typeDesignator, null, description, wakeTurbulenceCategory));
        Assertions.assertThrows(NullPointerException.class, () -> new AircraftData(registration, typeDesignator, model, null, wakeTurbulenceCategory));
        Assertions.assertThrows(NullPointerException.class, () -> new AircraftData(registration, typeDesignator, model, description, null));
    }
}
