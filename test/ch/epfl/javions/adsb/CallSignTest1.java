package ch.epfl.javions.adsb;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CallSignTest1 {

    @Test
    void testValidCallSign() {
        Assertions.assertDoesNotThrow(() -> new CallSign("ABC123"));
    }

    @Test
    void testEmptyCallSign() {
        Assertions.assertDoesNotThrow(() -> new CallSign(""));
    }
}