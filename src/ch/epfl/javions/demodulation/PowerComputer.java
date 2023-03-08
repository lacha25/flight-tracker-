package ch.epfl.javions.demodulation;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;


public class PowerComputer {
    private final short [] samplesTab;
    private final short [] eightLastSamples=new short[8];
    private final SamplesDecoder samplesDecoder;
    public PowerComputer(InputStream stream, int batchSize){
        Preconditions.checkArgument(batchSize%8==0 && batchSize>0);
        samplesTab=new short[batchSize*2];
        samplesDecoder=new SamplesDecoder(stream, 2*batchSize);
    }
    public int readBatch(int[] batch) throws IOException {
        Preconditions.checkArgument(batch.length== samplesTab.length/2);
        int nbSamples=samplesDecoder.readBatch(samplesTab);
        for (int i = 0; i < nbSamples; i+=2) {
            for (int k = 0; k < 2; k++) {
            for (int j = 7; j >0 ; j--) {
                eightLastSamples[j]=eightLastSamples[j-1];
            }
            eightLastSamples[k]=samplesTab[i+k];
            }
            int even=(int)Math.pow(-eightLastSamples[0]+eightLastSamples[2]-eightLastSamples[4]+eightLastSamples[6],2);
            int odd=(int)Math.pow(-eightLastSamples[1]+eightLastSamples[3]-eightLastSamples[5]+eightLastSamples[7],2);
            batch[i/2]=even+odd;
        }
        return nbSamples;
    }
}
