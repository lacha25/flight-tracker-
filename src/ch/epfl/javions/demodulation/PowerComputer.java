package ch.epfl.javions.demodulation;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;

/**
 *"calculateur de puissance" qui permet de calculer les échantillons de puissance du signal à partir des
 *  échantillons signés produits par un décodeur d'échantillons.
 */
public class PowerComputer {
    private final short [] samplesTab;
    private final short [] eightLastSamples;
    private final SamplesDecoder samplesDecoder;

    /**
     * Constructeur qui inialise le décodeur d'echantillon a partir du flot donné et crée le tableau qui contiendra les échantillons.
     * l'attribut eightLastSamples permet de conserver les 6 derniers échantillons lors de l'appel de la fonction
     * readBatch
     * @param stream flot d'entrée qui contient les octets de la radio AirSpy
     * @param batchSize taille d'un lot d'échantillons de puissance
     * @throws IllegalArgumentException si la taille des lots n'est pas un multiple de 8  ou strictement positif
     */
    public PowerComputer(InputStream stream, int batchSize){
        Preconditions.checkArgument(batchSize%8==0 && batchSize>0);
        samplesTab=new short[batchSize*2];
        samplesDecoder=new SamplesDecoder(stream, 2*batchSize);
        eightLastSamples=new short[Byte.SIZE];
    }

    /**
     *Rempli le tableau passé en paramètre d'echantillons de puissance calculés à partir de la formule donnée.
     * @param batch tableau d'entier qui sert à contenir les échantillons de puisqqance calculés par readBatch
     * @return int, le nombre d'échantillons de puissance qui ont été insérés dans le tableau passé en paramètre
     * @throws IOException
     * @throws IllegalArgumentException si la taille du tableau passé en paramètre n'est pas égale à la taille d'un lot
     */
    public int readBatch(int[] batch) throws IOException {
        Preconditions.checkArgument(batch.length== samplesTab.length/2);
        int nbSamples=samplesDecoder.readBatch(samplesTab);
        for (int i = 0; i < nbSamples; i+=2) {

            //rempli le tableau eightLastSamples de manière circulaire
            //le premier for réitère 2 fois la seconde boucle pour avoir 2 échantillons à la fois
            for (int k = 0; k < 2; k++) {
                for (int j = eightLastSamples.length-1; j >0 ; j--) {
                    eightLastSamples[j]=eightLastSamples[j-1];
                }
                eightLastSamples[k]=samplesTab[i+k];
            }


            int even=(int)Math.pow(-eightLastSamples[0]+eightLastSamples[2]-eightLastSamples[4]+eightLastSamples[6],2);
            int odd=(int)Math.pow(-eightLastSamples[1]+eightLastSamples[3]-eightLastSamples[5]+eightLastSamples[7],2);
            batch[i/2]=even+odd;
        }
        return nbSamples/2;
    }
}
