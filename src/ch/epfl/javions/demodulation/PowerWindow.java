package ch.epfl.javions.demodulation;
/*
 *  Author:     Mate
 *  Date:       05.03.23
 */

import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * Fenêtre de taille fixe sur une séquence d'échantillon de puissance produit par un calculateur de puissance
 */

public final class PowerWindow {
    private final static int BATCH_SIZE = 1<<16;
    private final PowerComputer powerComputer;
    private int[] currentBuffer;
    private int[] otherBuffer;
    private long currentPosition;
    private final int windowSize;
    private int batchPosition;
    private int numberSamples;

    /**
     *
     * @param stream, InputStream, flux d'entrée à partir duquel les échantillons de puissance sont lus
     * @param windowSize, int, la taille de la fenêtre, doit être strictement positive et ne pas dépasser BATCH_SIZE
     * @throws IOException, Exception, lancée si une erreur de lecture se produit
     */
    public PowerWindow(InputStream stream, int windowSize) throws IOException {
        Preconditions.checkArgument(0 < windowSize && windowSize <= BATCH_SIZE);
        this.powerComputer = new PowerComputer(stream, BATCH_SIZE);
        this.currentBuffer = new int[BATCH_SIZE];
        this.otherBuffer = new int[BATCH_SIZE];
        numberSamples = powerComputer.readBatch(currentBuffer);
        this.currentPosition = 0;
        this.windowSize = windowSize;
        this.batchPosition = 0;
    }

    /**
     *
     * @return int, la taille fixe de la fenêtre, windowSize
     */
    public int size() {
        return windowSize;
    }

    /**
     *
     * @return long, la position actuelle, currentPosition, de la fenêtre
     */
    public long position() {
        return currentPosition;
    }

    /**
     *
     * Indique si la fenêtre est pleine, si elle est remplie d'échantillons
     * @return boolean, true si la fenêtre est pleine, false sinon
     */
    public boolean isFull() {
        return windowSize<=numberSamples;
    }

    /**
     *
     * Retourne l'échantillon de puissance à la position spécifiée dans la fenêtre
     * @param i, int, la position de l'échantillon de puissance à récupérer
     * @throws IndexOutOfBoundsException, Exception, lancée si la position spécifiée est en dehors de la fenêtre.
     * @return int, l'échantillon de puissance à la position spécifiée
     */
    public int get(int i) {
        Objects.checkIndex(i,windowSize);
        if(batchPosition + i < currentBuffer.length)
            return currentBuffer[batchPosition + i];
        else
            return otherBuffer[batchPosition + i - currentBuffer.length];
    }

    /**
     *
     * Avance la fenêtre d'une position
     * @throws IOException, Exception, lancée si une erreur de lecture se produit
     */
    public void advance() throws IOException {
        currentPosition++;
        numberSamples--;
        batchPosition++;
        if (batchPosition + windowSize -1 == currentBuffer.length) {
            numberSamples += powerComputer.readBatch(otherBuffer);
        }
        else if(batchPosition == currentBuffer.length ){
            int[] temp = currentBuffer;
            currentBuffer = otherBuffer;
            otherBuffer = temp;
            batchPosition = 0;
        }
    }

    /**
     *
     * Avance la fenêtre d'un nombre spécifié de position en faisant appel à la méthode advance offset fois
     * @param offset, int, le nombre de positions dont sera avancée la fenêtre
     * @throws IOException, Exception, lancée si une erreur de lecture se produit
     */
    public void advanceBy(int offset) throws IOException {
        Preconditions.checkArgument(offset>=0);
        for (int i = 0 ; i < offset ; ++i)
            advance();
    }
}