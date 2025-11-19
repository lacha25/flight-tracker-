package ch.epfl.javions.demodulation;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class SamplesDecoderTest1 {

   

    @Test
    public void testReadBatchInvalidBatchSize() throws IOException {
        byte[] data = {0x00,(byte) 0x80, (byte) 0xFF, 0x7F};
        ByteArrayInputStream stream = new ByteArrayInputStream(data);

        SamplesDecoder decoder = new SamplesDecoder(stream, 2);

        short[] batch = new short[3];
        Assertions.assertThrows(IllegalArgumentException.class, () -> decoder.readBatch(batch));
    }

    @Test
    public void testConstructorNullStream() {
        Assertions.assertThrows(NullPointerException.class, () -> new SamplesDecoder(null, 2));
    }

    @Test
    public void testConstructorInvalidBatchSize() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SamplesDecoder(new ByteArrayInputStream(new byte[0]), -1));
    }
    @Test
    void readBatch() throws IOException {
        short[] expected = new short[]{-3, 8 ,-9 ,-8, -5 ,-8, -12, -16, -23 ,-9};
        short[] actual = new short[1201];


        InputStream stream = new FileInputStream("resources/Samples.bin");
       SamplesDecoder a = new SamplesDecoder(stream,1201);
                a.readBatch(actual);
       short[] br = Arrays.copyOfRange(actual,0,10);
        Assertions.assertArrayEquals(expected,br);
    }
}