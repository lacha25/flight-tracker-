package ch.epfl.javions.aircraft;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.net.URLDecoder;

import static java.nio.charset.StandardCharsets.UTF_8;

class AircraftDatabaseTest1 {

    private AircraftDatabase aircraftDatabase;

    @BeforeEach
    void setUp() {
        String fileAddress = getClass().getResource("/aircraft.zip").getFile();
        fileAddress = URLDecoder.decode(fileAddress, UTF_8);
        aircraftDatabase = new AircraftDatabase(fileAddress);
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
    @Test
    void testGetWithExistingIcaoAddress2() throws IOException {
        IcaoAddress icaoAddress = new IcaoAddress("0086FF");
        AircraftData aircraftData = aircraftDatabase.get(icaoAddress);
        Assertions.assertNotNull(aircraftData);
        Assertions.assertEquals("ZS-ALP", aircraftData.registration().string());
        Assertions.assertEquals("E135", aircraftData.typeDesignator().string());
        Assertions.assertEquals("EMBRAER ERJ-135", aircraftData.model());
        Assertions.assertEquals("L2J", aircraftData.description().string());
        Assertions.assertEquals(WakeTurbulenceCategory.MEDIUM, aircraftData.wakeTurbulenceCategory());
    }
}