package ch.epfl.javions.demodulation;/*
 *	Author:      Lancelot Charvillat
 *	Date:
 */

import ch.epfl.javions.ByteString;
import ch.epfl.javions.adsb.RawMessage;

import java.io.IOException;
import java.io.InputStream;

/**
 * démodulateur de messages ADS-B
 */
public final class AdsbDemodulator {
    private PowerWindow window;
    //horodatage qui est augmenté de 0.1 à chaque nouvel échantillon
    private long time;
    // calcule de la somme precedente qui est conservé pour la prochaine utilisation de nextMessage
    private double previousSum;
    // sommes à calculer pour trouver le préambule.
    private double nextSum,sumP,sumV;
    //taille d'un message
    private final static int  MESSAGESIZE=1200;
    //tableau de byte contenant un message entier
    private final byte[] bytesMessage=new byte[14];
    //octet représentant l'attribut DF, soit le format du message;
    private byte dfAttribut=0;
    // instance de RawmMesssage qui sera renvoyé lors de la recherche d'un nouveau message
    private RawMessage nextMessage;

    /**
     *crée une instance de Demodulateur a partir du flot passé en argument, qui va servir à l'initialisation d'une window
     * dont la taille est de 1200, la taille d'un message complet.
     * @param samplesStream flot de données contenant les échantillons
     * @throws IOException si une erreur d'entrée/sortie se produit lors de la création de l'objet de type PowerWindow
     */
    public AdsbDemodulator (InputStream samplesStream) throws IOException {
        window=new PowerWindow(samplesStream,MESSAGESIZE);
        previousSum=0;
        time=0;
    }
    private byte concatAdsbBitIntoBytes(int position) {
        byte bytes = 0;
        for (int i = position*8; i < Byte.SIZE*(1+position); i++) {
            if (window.get(80 + 10 * i) < window.get(85 + 10 * i)) {
                bytes <<= 1;
            } else {
                bytes = (byte) ((bytes << 1) | 1);
            }
        }return bytes;
    }

    /**
     *renvoie le prochain message ADS-B du flot d'échantillons passé au constructeur, ou null s'il n'y en a plus
     * @return RawMessage message suivant du flot d'echantillons, est égal a null si il n'y a plus d'echantillons.
     * @throws IOException en cas d'erreur d'entrée/sortie.
     */
    public RawMessage nextMessage()throws IOException{
        nextMessage=null;
        sumP= window.get(0)+window.get(10)+window.get(35)+window.get(45);
        while( nextMessage==null && window.isFull()){

            nextSum=window.get(1)+window.get(11)+window.get(36)+window.get(46);

            if(previousSum<sumP && nextSum<sumP){ // diminsih the calculs needed

                sumV= window.get(5)+window.get(15)+window.get(20)+window.get(25)+window.get(30)+window.get(40);

            if( sumP>=2*sumV){
                dfAttribut=concatAdsbBitIntoBytes(0);
                }
               if(RawMessage.size(dfAttribut)==RawMessage.LENGTH){

                    for (int i = 0; i < 14; i++) {
                        bytesMessage[i]=concatAdsbBitIntoBytes(i);
                    }
                    nextMessage=RawMessage.of(time*10,bytesMessage);
              }
               dfAttribut=0;//reduit le temps,pourquoi?

           }
            previousSum=sumP;
            sumP=nextSum;
            window.advance();
            time+=10;
        }
        window.advanceBy(MESSAGESIZE);
        time+=12000;
        return nextMessage;

    }
}
