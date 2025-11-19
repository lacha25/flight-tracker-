package ch.epfl.javions.adsb;

import ch.epfl.javions.ByteString;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

class AirbornePositionMessageTest1 {
    @Test
    void ofGivesCorrectIdentification() throws IOException {
        RawMessage rawMessage = new RawMessage(22831151, ByteString.ofHexadecimalString("8D49529958B302E6E15FA352306B"));
        RawMessage[] list = new RawMessage[384];

        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {

            AdsbDemodulator d = new AdsbDemodulator(s);
            int cont = 0;
            RawMessage m;
            while ((m = d.nextMessage()) != null) {
                list[cont] = m;
                cont++;
            }
            System.out.println(cont);

            for (RawMessage b : list) {
                AirbornePositionMessage message = AirbornePositionMessage.of(b);
                if(message != null){
                    System.out.println(message);
                }
            }
        }
    }
}