package ch.epfl.javions.aircraft;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


 class AircraftTest1 {
     @Test
     void testValidIcaoAddress() {
         Assertions.assertDoesNotThrow(() -> new IcaoAddress("4B1814"));
     }

     @Test
     void testInvalidIcaoAddress() {
         Assertions.assertThrows(IllegalArgumentException.class, () -> new IcaoAddress("1234"));
     }

     @Test
     void testEmptyIcaoAddress() {
         Assertions.assertThrows(IllegalArgumentException.class, () -> new IcaoAddress(""));
     }
     @Test
     void testValidAircraftRegistration() {
         Assertions.assertDoesNotThrow(() -> new AircraftRegistration("HB-JDC"));
     }

     @Test
     void testInvalidAircraftRegistration() {
         Assertions.assertThrows(IllegalArgumentException.class, () -> new AircraftRegistration("%$$ù"));
     }

     @Test
     void testEmptyAircraftRegistration() {
         Assertions.assertThrows(IllegalArgumentException.class, () -> new AircraftRegistration(""));
     }
     @Test
     void testValidAircraftTypeDesignator() {
         Assertions.assertDoesNotThrow(() -> new AircraftTypeDesignator("A20N"));
     }

     @Test
     void testEmptyAircraftTypeDesignator() {
         Assertions.assertDoesNotThrow(() -> new AircraftTypeDesignator(""));
     }
     @Test
     void testValidAircraftDescription() {
         Assertions.assertDoesNotThrow(() -> new AircraftDescription("L2J"));
     }
     @Test
     void testInvalidAircraftDescription() {
         Assertions.assertThrows(IllegalArgumentException.class, () -> new AircraftDescription("/////"));
     }
     @Test
     void testInvalidAircraftTypeDesignator() {
         Assertions.assertThrows(IllegalArgumentException.class, () -> new AircraftTypeDesignator("/////"));
     }
     @Test
     void testEmptyAircraftDescription() {
         Assertions.assertDoesNotThrow(() -> new AircraftDescription(""));
     }

     @Test
     void testWakeTurbulenceCategoryConversion() {
         Assertions.assertEquals(WakeTurbulenceCategory.LIGHT, WakeTurbulenceCategory.of("L"));
         Assertions.assertEquals(WakeTurbulenceCategory.MEDIUM, WakeTurbulenceCategory.of("M"));
         Assertions.assertEquals(WakeTurbulenceCategory.HEAVY, WakeTurbulenceCategory.of("H"));
         Assertions.assertEquals(WakeTurbulenceCategory.UNKNOWN, WakeTurbulenceCategory.of("X"));
     }

 }

