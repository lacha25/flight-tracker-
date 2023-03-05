package ch.epfl.javions.demodulation;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public class SamplesDecoder {
    private final InputStream flot;
    private final byte [] tab ;

    public SamplesDecoder(InputStream stream, int batchSize){
        Preconditions.checkArgument(batchSize>0);
        flot = Objects.requireNonNull(stream);
        tab=new byte[batchSize*2];

    }
    public int readBatch(short[] batch) throws IOException{
        Preconditions.checkArgument(batch.length==tab.length/2);
        int count=flot.readNBytes(tab,0, tab.length);
        for (int i = 0; i < count; i += 2) {
            short samples = (short)((tab[i + 1] << Byte.SIZE) | (tab[i] & 0xFF));
            samples = (short)(samples - (1 << 11));
            batch[i / 2] = samples;
        }
        return count/2;

    }
}
