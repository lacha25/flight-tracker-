package ch.epfl.javions.demodulation;

import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
/*
 *	Author:      Youssef Chelaifa
 *	Date:
 */

import java.util.Arrays;
import java.util.Base64;

public class PowerWindowTest1 {
    private String data = getClass().getResource("/samples.bin").getFile();

    @Test
    void samplesDecoderTest() throws FileNotFoundException, IOException{

        final int BATCH_SIZE = 10;


        try (InputStream stream = new FileInputStream(data);){
            SamplesDecoder a = new SamplesDecoder(stream, BATCH_SIZE);

            short[] results = new short[BATCH_SIZE];
            int actuallyRead = a.readBatch(results);

            short[] expected = new short[]{-3,8,-9,-8,-5,-8,-12,-16,-23,-9};

            assertEquals(actuallyRead, BATCH_SIZE);
            assertArrayEquals(expected, results);

        }

    }

    @Test
    void powerComputerTest() throws FileNotFoundException, IOException{
        final int BATCH_SIZE = 8;


        try(InputStream stream = new FileInputStream(data);){
            PowerComputer powerComputer = new PowerComputer(stream, BATCH_SIZE);

            int[] result = new int[BATCH_SIZE];

            int actuallyRead = powerComputer.readBatch(result);

            /*for (int i = 0; i < result.length; i++) {
                System.out.print(result[i] + " ");
            }*/

            int[] expected = new int[]{73,292,65,745,98,4226,12244,25722};


            assertEquals(actuallyRead, BATCH_SIZE);
            assertArrayEquals(expected, result);
        }
    }

    @Test
    void powerWindowMultipleTestsOnData() throws IOException, FileNotFoundException{

        try(InputStream stream = new FileInputStream(data);){
            PowerWindow powerWindow = new PowerWindow(stream, 5);

            int[] expected = new int[]{73,292,65,745,98/*,4226,12244,25722*/};

            assertEquals(5, powerWindow.size());

            assertEquals(0, powerWindow.position());

            int[] actual = new int[5];

            for (int i = 0; i < expected.length; i++) {
                actual[i] = powerWindow.get(i);
            }

            assertArrayEquals(expected, actual);

            powerWindow.advanceBy(5);

            assertEquals(5, powerWindow.position());

            expected = new int[]{4226,12244,25722,36818,23825};

            for (int i = 0; i < expected.length; i++) {
                actual[i] = powerWindow.get(i);
            }

            assertArrayEquals(expected, actual);

            powerWindow.advanceBy(17);
            assertEquals(17 + 5, powerWindow.position());

            while(powerWindow.isFull())
            {
                System.out.print(powerWindow.get(0) + " ");
                powerWindow.advance();
            }

        }
    }


    @Test
    void powerWindowisFullWorksAtBoundary() throws IOException{
        try(InputStream stream = new FileInputStream(data);){
            PowerWindow powerWindow = new PowerWindow(stream, 5);

            while(powerWindow.position() < 1196){
                powerWindow.advance();
                assertTrue(powerWindow.isFull());
            }
            assertTrue(powerWindow.isFull());
            powerWindow.advance();
            assertFalse(powerWindow.isFull());
        }
    }
    @Test
    public void testGetValidIndex() throws IOException {
        /**Mettre BatchSize à 8 pour tester le changement de tableau, le changement d'index */
        int[] tab = new int[]{73, 292, 65, 745, 98, 4226, 12244, 25722};
        int[] tab1 = new int[]{36818, 23825, 10730, 1657, 1285, 1280, 394, 521};
        int[] tab2 = new int[]{1370, 200, 292, 290, 106, 116, 194, 64};
        int[] tab3 = new int[]{37, 50, 149, 466, 482, 180, 148, 5576};//466
        InputStream stream = new FileInputStream("resources/Samples.bin");
        int windowSize = 5;
        PowerWindow window = new PowerWindow(stream, windowSize);

        assertEquals(tab[0], window.get(0));
        assertEquals(tab[1], window.get(1));
        assertEquals(tab[2], window.get(2));
        assertEquals(tab[3], window.get(3));
        assertEquals(tab[4], window.get(4));

        window.advanceBy(8);
        assertEquals(tab1[0], window.get(0));
        assertEquals(tab1[1], window.get(1));
        assertEquals(tab1[2], window.get(2));
        assertEquals(tab1[3], window.get(3));
        assertEquals(tab1[4], window.get(4));

        window.advanceBy(8);
        assertEquals(tab2[0], window.get(0));
        assertEquals(tab2[1], window.get(1));
        assertEquals(tab2[2], window.get(2));
        assertEquals(tab2[3], window.get(3));
        assertEquals(tab2[4], window.get(4));

        window.advanceBy(6);
        assertEquals(tab2[6], window.get(0));
        assertEquals(tab2[7], window.get(1));
        assertEquals(tab3[0], window.get(2));
        assertEquals(tab3[1], window.get(3));
        assertEquals(tab3[2], window.get(4));

    }

    @Test
    public void testIsFull() throws IOException {
        InputStream stream = new ByteArrayInputStream(new byte[40]);
        /** 40 représente la taille d'un flot d'octet en entrée,
         * dont découlent 20 échantillons, dont découlent 10 échantillons de puissance
         * donc décaler de 5 la fenêtre la laisse remplie, puis la redécaler entraine qu'elle n'est plus remplie*/
        int windowSize = 5;
        PowerWindow window = new PowerWindow(stream, windowSize);
        window.advanceBy(5);
        assertTrue(window.isFull());

        window.advance();
        assertFalse(window.isFull());
    }

    @Test
    void checkGet() throws IOException{
        String d = getClass().getResource("/samples.bin").getFile();
        d = URLDecoder.decode(d, StandardCharsets.UTF_8);
        InputStream file=new FileInputStream(d);
        PowerWindow powerWindow = new PowerWindow(file, 2);
        powerWindow.advanceBy(8);
        assertEquals(23825, powerWindow.get(1));
        file.close();

    }

    @Test
    void checkIsFull() throws IOException{
        String d = getClass().getResource("/samples.bin").getFile();
        d = URLDecoder.decode(d, StandardCharsets.UTF_8);
        InputStream file=new FileInputStream(d);
        PowerWindow powerWindow = new PowerWindow(file, 2);
        powerWindow.advanceBy(1197);
        assertTrue(powerWindow.isFull());
        file.close();

    }

    @Test
    void returnTheGoodWindowSize() throws IOException {
        String d = getClass().getResource("/samples.bin").getFile();
        d = URLDecoder.decode(d, StandardCharsets.UTF_8);
        InputStream stream = new FileInputStream(d);
        PowerWindow powerWindow = new PowerWindow(stream,5);
        assertEquals(5, powerWindow.size());
    }

    @Test
    void position() throws IOException {
        String d = getClass().getResource("/samples.bin").getFile();
        d = URLDecoder.decode(d, StandardCharsets.UTF_8);
        InputStream stream = new FileInputStream(d);
        PowerWindow powerWindow = new PowerWindow(stream,5);
        for (int i = 0; i < 100; i++) {
            assertEquals(i,powerWindow.position());
            powerWindow.advance();
        }
    }

    @Test
    void get() throws IOException {//je change les tableaux à une taille de 8 genre la batchsize des échantillons de puissance
        String d = getClass().getResource("/samples.bin").getFile();
        d = URLDecoder.decode(d, StandardCharsets.UTF_8);
        InputStream stream = new FileInputStream(d);
        PowerWindow powerWindow = new PowerWindow(stream,3);
        powerWindow.advanceBy(6);
        assertEquals(36818,powerWindow.get(2));
    }


    @Test
    void isFull() throws IOException {//je change les tableaux à une taille de 800 (batchsize des échantillons de puissances
        String d = getClass().getResource("/samples.bin").getFile();
        d = URLDecoder.decode(d, StandardCharsets.UTF_8);
        InputStream stream = new FileInputStream(d);
        PowerWindow powerWindow = new PowerWindow(stream,5);
        for (int i = 0; i < 1197; i++) {
            if(i==797){
                powerWindow.isFull();
            }
            powerWindow.advance();
        }
        assertFalse(powerWindow.isFull());
    }



    @Test
    void testValidPowerComputer() throws IOException {
        String stream2 = getClass().getResource("/samples.bin").getFile();
        stream2 = URLDecoder.decode(stream2 , StandardCharsets.UTF_8);
        InputStream stream = new FileInputStream(stream2);
        SamplesDecoder test = new SamplesDecoder(stream, 2402);
        PowerComputer test2 = new PowerComputer(stream , 9608);

        short [] batch = new short[2402];
        int [] batch2 = new int[9608];
        int a = test2.readBatch(batch2);
        for (int i = 0; i < 10 ; ++i) {
            System.out.println(batch2[i]);
        }
    }

    @Test
    void constructorThrowsOnInvalidBatchSize() {
        assertThrows(IllegalArgumentException.class, () -> new PowerComputer(new ByteArrayInputStream(new byte[0]), -1));
        assertThrows(IllegalArgumentException.class, () -> new PowerComputer(new ByteArrayInputStream(new byte[0]), 7));
    }

    @Test
    void constructorDoesNotThrowOnValidArguments() {
        assertDoesNotThrow(() -> new PowerComputer(new ByteArrayInputStream(new byte[0]), 8));
    }

    @Test
    void readBatchThrowsOnInvalidBatchsize() throws IOException {
        InputStream stream = new FileInputStream("resources/samples.bin");
        PowerComputer powerComputer = new PowerComputer(stream, 64);
        int[] actual = new int[128]; // 64 * 2, could be any number != 64
        assertThrows(IllegalArgumentException.class, () -> powerComputer.readBatch(actual));
    }


    @Test
    void readBatchTest() throws IOException {
        int[] expected = new int[]{73, 292, 65, 745, 98, 4226, 12244, 25722, 36818, 23825};
        int[] actual = new int[1200];

        InputStream stream = new FileInputStream("resources/samples.bin");
        PowerComputer powerComputer = new PowerComputer(stream, 1200);
        int powered = powerComputer.readBatch(actual);
        for (int i = 0; i < 10; i++) {
            assertEquals(expected[i], actual[i]);
        }
    }

    @Test
    void powerWindowGivesCorrectDataPlot() throws IOException{
        String stream2 = getClass().getResource("/samples.bin").getFile();
        stream2 = URLDecoder.decode(stream2 , StandardCharsets.UTF_8);

        InputStream stream = new FileInputStream(stream2);
        PowerComputer powerComputer = new PowerComputer(stream, 1200);
        PowerWindow powerWindow = new PowerWindow(stream, 5);
        while(powerWindow.get(0) != 0)//si j utilise un batchsize plus petit, il aura des problemes
        {
            System.out.println(powerWindow.get(0) + " ");
            powerWindow.advance();
        }
    }

    @Test
    public void checkAnotherGet() throws IOException {
        String stream2 = getClass().getResource("/samples.bin").getFile();
        stream2 = URLDecoder.decode(stream2 , StandardCharsets.UTF_8);
        InputStream stream = new FileInputStream(stream2);

        PowerWindow powerWindow = new PowerWindow(stream, 5);
        powerWindow.advanceBy(7);
        assertEquals(1657,powerWindow.get(4));


    }
    private static final int BATCH_SIZE = 1 << 16;
    private static final int BATCH_SIZE_BYTES = bytesForPowerSamples(BATCH_SIZE);
    private static final int STANDARD_WINDOW_SIZE = 1200;
    private static final int BIAS = 1 << 11;

    private static int bytesForPowerSamples(int powerSamplesCount) {
        return powerSamplesCount * 2 * Short.BYTES;
    }

    @Test
    void powerWindowConstructorThrowsWithInvalidWindowSize() throws IOException {
        try (var s = InputStream.nullInputStream()) {
            assertThrows(IllegalArgumentException.class, () -> new PowerWindow(s, 0));
            assertThrows(IllegalArgumentException.class, () -> new PowerWindow(s, -1));
            assertThrows(IllegalArgumentException.class, () -> new PowerWindow(s, (1 << 16) + 1));
        }
    }

    @Test
    void powerWindowSizeReturnsWindowSize() throws IOException {
        try (var s = InputStream.nullInputStream()) {
            for (var i = 1; i <= 1 << 16; i <<= 1) {
                var w = new PowerWindow(s, i);
                assertEquals(i, w.size());
            }
        }
    }

    @Test
    void powerWindowPositionIsCorrectlyUpdatedByAdvance() throws IOException {
        var batches16 = new byte[BATCH_SIZE_BYTES * 16];
        try (var s = new ByteArrayInputStream(batches16)) {
            var w = new PowerWindow(s, STANDARD_WINDOW_SIZE);
            var expectedPos = 0L;

            assertEquals(expectedPos, w.position());

            w.advance();
            expectedPos += 1;
            assertEquals(expectedPos, w.position());

            w.advanceBy(BATCH_SIZE);
            expectedPos += BATCH_SIZE;
            assertEquals(expectedPos, w.position());

            w.advanceBy(BATCH_SIZE - 1);
            expectedPos += BATCH_SIZE - 1;
            assertEquals(expectedPos, w.position());

            w.advance();
            expectedPos += 1;
            assertEquals(expectedPos, w.position());
        }
    }

    @Test
    void powerWindowAdvanceByCanAdvanceOverSeveralBatches() throws IOException {
        var bytes = bytesForZeroSamples(16);

        var batchesToSkipOver = 2;
        var inBatchOffset = 37;
        var offset = batchesToSkipOver * BATCH_SIZE + inBatchOffset;
        var sampleBytes = Base64.getDecoder().decode(PowerComputerTest1.SAMPLES_BIN_BASE64);
        System.arraycopy(sampleBytes, 0, bytes, bytesForPowerSamples(offset), sampleBytes.length);

        try (var s = new ByteArrayInputStream(bytes)) {
            var w = new PowerWindow(s, STANDARD_WINDOW_SIZE);
            w.advanceBy(inBatchOffset);
            w.advanceBy(batchesToSkipOver * BATCH_SIZE);
            var expected = Arrays.copyOfRange(PowerComputerTest1.POWER_SAMPLES, 0, STANDARD_WINDOW_SIZE);
            var actual = new int[STANDARD_WINDOW_SIZE];
            for (var i = 0; i < STANDARD_WINDOW_SIZE; i += 1) actual[i] = w.get(i);
            assertArrayEquals(expected, actual);
        }
    }

    @Test
    void powerWindowIsFullWorks() throws IOException {
        var twoBatchesPlusOneWindowBytes =
                bytesForPowerSamples(BATCH_SIZE * 2 + STANDARD_WINDOW_SIZE);
        var twoBatchesPlusOneWindow = new byte[twoBatchesPlusOneWindowBytes];
        try (var s = new ByteArrayInputStream(twoBatchesPlusOneWindow)) {
            var w = new PowerWindow(s, STANDARD_WINDOW_SIZE);
            assertTrue(w.isFull());

            w.advanceBy(BATCH_SIZE);
            assertTrue(w.isFull());

            w.advanceBy(BATCH_SIZE);
            assertTrue(w.isFull());

            w.advance();
            assertFalse(w.isFull());
        }
    }

    @Test
    void powerWindowGetWorksOnGivenSamples() throws IOException {
        try (var sampleStream = PowerComputerTest1.getSamplesStream()) {
            var windowSize = 100;
            var w = new PowerWindow(sampleStream, windowSize);
            for (var offset = 0; offset < 100; offset += 1) {
                var expected = Arrays.copyOfRange(PowerComputerTest1.POWER_SAMPLES, offset, offset + windowSize);
                var actual = new int[windowSize];
                for (var i = 0; i < windowSize; i += 1) actual[i] = w.get(i);
                assertArrayEquals(expected, actual);
                w.advance();
            }
        }
    }

    @Test
    void powerWindowGetWorksAcrossBatches() throws IOException {
        byte[] bytes = bytesForZeroSamples(2);
        var firstBatchSamples = STANDARD_WINDOW_SIZE / 2 - 13;
        var offset = BATCH_SIZE_BYTES - bytesForPowerSamples(firstBatchSamples);
        var sampleBytes = Base64.getDecoder().decode(PowerComputerTest1.SAMPLES_BIN_BASE64);
        System.arraycopy(sampleBytes, 0, bytes, offset, sampleBytes.length);
        try (var s = new ByteArrayInputStream(bytes)) {
            var w = new PowerWindow(s, STANDARD_WINDOW_SIZE);
            w.advanceBy(BATCH_SIZE - firstBatchSamples);
            for (int i = 0; i < STANDARD_WINDOW_SIZE; i += 1)
                assertEquals(PowerComputerTest1.POWER_SAMPLES[i], w.get(i));
        }
    }

    private static byte[] bytesForZeroSamples(int batchesCount) {
        var bytes = new byte[BATCH_SIZE_BYTES * batchesCount];

        var msbBias = BIAS >> Byte.SIZE;
        var lsbBias = BIAS & ((1 << Byte.SIZE) - 1);
        for (var i = 0; i < bytes.length; i += 2) {
            bytes[i] = (byte) lsbBias;
            bytes[i + 1] = (byte) msbBias;
        }
        return bytes;
    }



}