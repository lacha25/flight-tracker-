package ch.epfl.javions.demodulation;
import ch.epfl.javions.adsb.RawMessage;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * démodulateur de messages ADS-B
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class AdsbDemodulator {

    private final static int  MESSAGESIZE=1200;
    private final static int PREAMBULE_SIZE=80;
    private final static int TIME_INTERVAL=100;
    private final static int PERIOD_SIZE=5;
    private final PowerWindow window;
    //horodatage qui est augmenté de 0.1 à chaque nouvel échantillon
    private double previousSum;
    //taille d'un message

    //tableau de byte contenant un message entier
    private final byte[] bytesMessage=new byte[RawMessage.LENGTH];

    /**
     *crée une instance de Demodulateur a partir du flot passé en argument, qui va servir à l'initialisation d'une window
     * dont la taille est de 1200, la taille d'un message complet.
     * @param samplesStream flot de données contenant les échantillons
     * @throws IOException si une erreur d'entrée/sortie se produit lors de la création de l'objet de type PowerWindow
     */
    public AdsbDemodulator (InputStream samplesStream) throws IOException {
        window=new PowerWindow(samplesStream,MESSAGESIZE);
        previousSum=0;
    }


    /**
     *renvoie le prochain message ADS-B du flot d'échantillons passé au constructeur, ou null s'il n'y en a plus
     * @return RawMessage message suivant du flot d'echantillons, est égal a null si il n'y a plus d'echantillons.
     * @throws IOException en cas d'erreur d'entrée/sortie.
     */
    public RawMessage nextMessage()throws IOException{
        // instance de RawmMesssage qui sera renvoyé lors de la recherche d'un nouveau message
        RawMessage nextMessage = null;
        double sumP = window.get(0) + window.get(10) + window.get(35) + window.get(45);
        while( nextMessage == null && window.isFull()){
            // sommes à calculer pour trouver le préambule.
            double nextSum = window.get(1) + window.get(11) + window.get(36) + window.get(46);

            if(previousSum< sumP && nextSum < sumP){

                double sumV = window.get(5) + window.get(15) + window.get(20) +
                        window.get(25) + window.get(30) + window.get(40);
                if( sumP >=2 * sumV) {
                    //octet représentant l'attribut DF, soit le format du message;
                    byte dfAttribut = concatAdsbBitIntoBytes(0);

                    if (RawMessage.size(dfAttribut) == RawMessage.LENGTH) {
                        bytesMessage[0] = dfAttribut;
                        for (int i = 1; i < RawMessage.LENGTH; i++) {
                            bytesMessage[i] = concatAdsbBitIntoBytes(i);
                        }
                        nextMessage = RawMessage.of(window.position() * TIME_INTERVAL, bytesMessage);
                    }
                }
            }
            previousSum= sumP;
            sumP = nextSum;
            window.advance();
        }
      window.advanceBy(MESSAGESIZE);
        return nextMessage;
    }
    /*
    Determine la valeur des bits composant le message adsb
     */
    private byte concatAdsbBitIntoBytes(int position) {
        byte bytes = 0;
        for (int i = position*Byte.SIZE; i < Byte.SIZE*(1+position); i++) {
            bytes <<= 1;
            if (window.get(PREAMBULE_SIZE + 10 * i) >= window.get(PREAMBULE_SIZE+PERIOD_SIZE + 10 * i)) {
                bytes |= 1;
            }
        }return bytes;
    }
}
