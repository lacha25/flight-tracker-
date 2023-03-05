package ch.epfl.javions.demodulation;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PowerComputerTest {

    @Test
    void readBatch() throws IOException {
        int[] actualb = new int[9608];

        int  [] expectedPower = new int[]{73,292,65,745,98,4226,12244,25722,36818,23825};
        InputStream stream = new FileInputStream("resources/Samples.bin");

        PowerComputer b =new PowerComputer(stream,9608);
        b.readBatch(actualb);
        int[] cr = Arrays.copyOfRange(actualb,0,10);
        assertArrayEquals(expectedPower,cr);
    }
}