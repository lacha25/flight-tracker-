
package ch.epfl.javions.demodulation;

import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;

/**
 * calculateur de puissance
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
   */

public final class PowerComputer {
    public static final int NB_OF_SAMPLES = 8;
    private final short [] samplesTab;
    private final short [] eightLastSamples=new short[Byte.SIZE];
    private final SamplesDecoder samplesDecoder;
    /**
     *"calculateur de puissance" qui permet de calculer les échantillons de puissance du signal à partir des
     *  échantillons signés produits par un décodeur d'échantillons.
     *  @param stream flot d'entré contenant des octets représentant des échantillons au format utilisé par la AirSpy
     *@param batchSize taille d'un lot d'échantillon
     *
     *@throws IllegalArgumentException si la taille du lot est inférierue ou égale à 0
     */
    public PowerComputer(InputStream stream, int batchSize){
        Preconditions.checkArgument(batchSize%Byte.SIZE==0 && batchSize>0);
        samplesTab=new short[batchSize*Short.BYTES];
        samplesDecoder=new SamplesDecoder(stream, Short.BYTES*batchSize);
    }
    /**
     *Rempli le tableau passé en paramètre d'echantillons de puissance calculés à partir de la formule donnée.
     * @param batch tableau d'entier qui sert à contenir les échantillons de puisqqance calculés par readBatch
     * @return int, le nombre d'échantillons de puissance qui ont été insérés dans le tableau passé en paramètre
     * @throws IOException
     * @throws IllegalArgumentException si la taille du tableau passé en paramètre n'est pas égale à la taille d'un lot
     */
    public int readBatch(int[] batch) throws IOException {
        Preconditions.checkArgument(batch.length== samplesTab.length/Short.BYTES);
        int nbSamples=samplesDecoder.readBatch(samplesTab);
        for (int i = 0; i < nbSamples; i+=2) {
            eightLastSamples[i%Byte.SIZE]=samplesTab[i];
            eightLastSamples[(i+1)%Byte.SIZE]=samplesTab[i+1];
            int even=(int)Math.pow(-eightLastSamples[i% NB_OF_SAMPLES]+eightLastSamples[(i+2)% NB_OF_SAMPLES]-eightLastSamples[(i+4)% NB_OF_SAMPLES]+eightLastSamples[(i+6)% NB_OF_SAMPLES],2);
            int odd=(int)Math.pow(-eightLastSamples[(i+1)% NB_OF_SAMPLES]+eightLastSamples[(i+3)% NB_OF_SAMPLES]-eightLastSamples[(i+5)% NB_OF_SAMPLES]+eightLastSamples[(i+7)% NB_OF_SAMPLES],2);
            batch[i/Short.BYTES]=even+odd;
        }
        return nbSamples/Short.BYTES;
    }
}