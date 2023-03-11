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
        int[] actualb = new int[1208];

        int  [] expectedPower = new int[]{73,292,65,745,98,4226,12244,25722,36818,23825};
        InputStream stream = new FileInputStream("resources/Samples.bin");

        PowerComputer b =new PowerComputer(stream,1208);
        b.readBatch(actualb);
        System.out.println(Arrays.toString(actualb));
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
    @Test
    void readBatch3() throws IOException {
        short[] expected = new short[]{-3,8,-9,-8,-5,-8,-12,-16,-23,-9,-17,-66,6,37,-21,-65,-1,19,-6,-30,-37,-11,-13,2,-13,1,-5,4,-18,-10,-6,-2,-16,-17,-18,
                -15,-2,-16,-11,-5,-22,-13,-17,-14,-11,-19,-16,-10,-16,-6,-6,-10,-16,-21,-5,-12,-14,-12,-13,-15,8,-13,-67,0,29,-8,-57,-4,15,13,-17,
                -18,-20,-25,-21,-14,-11,-13,-12,5,8,-42,-42,24,25,-37,-45,18,21,-9,-20,-25,-32,-12,-5,-10,-8,-12,-9,-13,-10,-23,-21,-14,1,-12,-12,
                -10,-13,-15,-10,-5,-9,-7,-3,-11,-9,-15,-2,-17,-10,-19,-21,-10,-12,-14,-8,-13,-8,-9,-13,-9,-18,-20,-9,-21,-16,-2,-13,-12,-16,-7,-14,
                -18,-12,-11,-6,-11,-18,-18,11,-37,-62,18,35,-8,-49,0,18,6,-23,-30,-20,-19,-19,-11,-11,-6,-10,-17,-7,-10,-11,-12,-19,-19,-10,-9,-4,
                -14,-38,-19,48,-6,-54,-32,24,2,-38,-38,-12,-6,-5,0,-3,-1,-4,-14,-23,-15,0,-16,-66,-6,31,-4,-59,-27,21,12,-2,-24,-14,-30,-19,-17,
                -26,-5,-13,-19,22,-18,-63,-7,45,-15,-48,-12,47,0,-56,-14,20,2,-63,-10,38,2,-54,-38,-16,-10,-5,-8,-10,-9,-11,-11,-10,-4,-24,-51,-12,
                33,-3,-57,-6,28,11,-36,-36,-16,-14,-1,-5,-6,-13,-9,-2,-5,-10,-1,-21,-3,2,-9,-17,-18,-16,-9,-7,-52,-34,32,7,-56,-33,27,4,-41,-39,29,
                11,-60,-40,28,11,-36,-33,-3,-4,-1,-10,-1,-13,-11,-12,-10,-13,-11,-11,-1,-21,-20,0,-11,-11,-10,-11,1,-26,-56,6,43,-31,-63,-1,37,-32,
                -67,0,42,-19,-58,-3,33,-29,-55,-20,10,17,4,-2,-13,-16,-14,-15,-27,-17,-11,-3,-17,-3,-6,-7,-13,-24,-8,-9,-6,1,-33,-39,15,21,-45,
                -40,8,22,-1,-30,-37,-19,-10,-7,-20,-4,-18,-8};
        short[] actual = new short[1201];

        InputStream stream = new FileInputStream("/Users/lancelot/Desktop/EPFL/BA2/pratique_prog/Javions/resources/samples.bin");
        SamplesDecoder a = new SamplesDecoder(stream,1201);
        a.readBatch(actual);
        short[] br = Arrays.copyOfRange(actual,0,379);

        assertArrayEquals(expected,br);
    }

}