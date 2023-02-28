package ch.epfl.javions.aircraft;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;

class AircraftDatabaseTest {

    private AircraftDatabase aircraftDatabase;

    @BeforeEach
    void setUp() {
        String fileName = "14.csv";
        aircraftDatabase = new AircraftDatabase(fileName);
    }

    @Test
    void testGetWithExistingIcaoAddress() throws IOException {
        IcaoAddress icaoAddress = new IcaoAddress("4B1814");
        AircraftData aircraftData = aircraftDatabase.get(icaoAddress);
        Assertions.assertNotNull(aircraftData);
        Assertions.assertEquals("HB-JDC", aircraftData.registration().string());
        Assertions.assertEquals("A20N", aircraftData.typeDesignator().string());
        Assertions.assertEquals("AIRBUS A-320neo", aircraftData.model());
        Assertions.assertEquals("L2J", aircraftData.description().string());
        Assertions.assertEquals(WakeTurbulenceCategory.MEDIUM, aircraftData.wakeTurbulenceCategory());
    }

    @Test
    void testGetWithNonExistingIcaoAddress() throws IOException {
        IcaoAddress icaoAddress = new IcaoAddress("000000");
        AircraftData aircraftData = aircraftDatabase.get(icaoAddress);
        Assertions.assertNull(aircraftData);
    }

    @Test
    void testGetWithNullIcaoAddress() {
        Assertions.assertThrows(NullPointerException.class, () -> aircraftDatabase.get(null));
    }
}