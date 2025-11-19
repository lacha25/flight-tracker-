package ch.epfl.javions.demodulation;


import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 *décodeur d'échantillons utilisant le flot d'entrée donné pour obtenir
 * les octets de la radio AirSpy et produisant les échantillons par lots de taille donnée
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class SamplesDecoder {
    private final InputStream flot;
    private final byte [] tab ;
    private static final int  NORMALIZING_VALUE=1 << 11;
    private final static int UNSIGN_HALF_BITS=0xF00;
    /**
     * @param stream flot d'entré contenant des octets représentant des échantillons au format utilisé par la AirSpy
     * @param batchSize taille d'un lot d'échantillon
     * @throws IllegalArgumentException si la taille du lot est inférierue ou égale à 0
     * @throws NullPointerException si le stream passé en paramètre est nul
     */
    public SamplesDecoder(InputStream stream, int batchSize){
        Preconditions.checkArgument(batchSize>0);
        flot = Objects.requireNonNull(stream);
        tab=new byte[batchSize*Short.BYTES];
    }

    /**
     * @param batch Tableau servant à contenir les échantillions calculés par la méthode readBatch
     * @return int, le nombre d'échantillons qui ont été inséré dans le tableau mis en paramètre
     * @throws IOException
     * @throws IllegalArgumentException si la taille du tableau en paramètre n'est pas égal à la
     * taille d'un lot
     */
    public int readBatch(short[] batch) throws IOException{
        Preconditions.checkArgument(batch.length==tab.length/2);
        int count=flot.readNBytes(tab,0, tab.length);
        for (int i = 0; i < count; i += Short.BYTES) {
            short samples = (short)((tab[i + 1] << Byte.SIZE) & UNSIGN_HALF_BITS | (Byte.toUnsignedInt(tab[i])));
            samples = (short)(samples -NORMALIZING_VALUE );
            batch[i / Short.BYTES] = samples;
        }
        return count/Short.BYTES;

    }
}
