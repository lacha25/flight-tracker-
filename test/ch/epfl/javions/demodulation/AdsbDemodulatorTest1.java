package ch.epfl.javions.demodulation;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import ch.epfl.javions.adsb.RawMessage;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

public class AdsbDemodulatorTest1 {
    @Test
    void PrintRawMessages () throws IOException {
            String f = "/Users/lancelot/Desktop/EPFL/BA2/pratique_prog/Javions/resources/samples_20230304_1442.bin";
            try (InputStream s = new FileInputStream(f)) {
                AdsbDemodulator d = new AdsbDemodulator(s);
                RawMessage m;
                int count=0;
                while ((m = d.nextMessage()) != null) {
                    System.out.println(m);
                    count+=1;
                    System.out.println(count);
                }
            }
        }
        @Test
    void SizeTest(){
            assertEquals(14, RawMessage.size((byte) 0b10001000));
            assertEquals(14, RawMessage.size((byte) 0b10001010));
            assertEquals(14, RawMessage.size((byte) 0b10001111));
            assertEquals(14, RawMessage.size((byte) 0b10001001));
            assertEquals(14, RawMessage.size((byte) 0b10001100));

        }
    @Test
    public void testNextMessageNoMessage() throws IOException {
        byte[] samples = new byte[1200/4];
        InputStream inputStream = new ByteArrayInputStream(samples);
        AdsbDemodulator demodulator = new AdsbDemodulator(inputStream);

        RawMessage message = demodulator.nextMessage();

        assertNull(message);
    }


    }

