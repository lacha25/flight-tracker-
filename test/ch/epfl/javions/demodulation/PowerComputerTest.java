package ch.epfl.javions.demodulation;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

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
    @Test
    public void testReadBatchThrowsExceptionForInvalidBatchLength() throws IOException {
        PowerComputer powerComputer = new PowerComputer(new ByteArrayInputStream(new byte[0]), 16);
        int[] batch = new int[8];
        assertThrows(IllegalArgumentException.class, () -> powerComputer.readBatch(batch));
    }
    @Test
    public void testReadBatchThrowsExceptionForInvalidBatchSize() throws IOException {
        PowerComputer powerComputer = new PowerComputer(new ByteArrayInputStream(new byte[0]), 16);
        int[] batch = new int[10];
        assertThrows(IllegalArgumentException.class, () -> powerComputer.readBatch(batch));
    }
    @Test
    public void testConstructorThrowsExceptionForInvalidBatchSize() {
        assertThrows(IllegalArgumentException.class, () -> new PowerComputer(new ByteArrayInputStream(new byte[0]), 7));
    }
    @Test
    void readBatch2() throws IOException {
        int[] expected1 = new int[]{73, 292, 65, 745, 98, 4226, 12244, 25722, 36818, 23825};
        int[] actual1 = new int[600];

        InputStream stream = new FileInputStream("resources/Samples.bin");
        PowerComputer z = new PowerComputer(stream, 600);
        z.readBatch(actual1);
        int[] br1 = Arrays.copyOfRange(actual1, 0, 10);
        assertArrayEquals(expected1, br1);
    }
}