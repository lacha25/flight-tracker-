package ch.epfl.javions.gui;

import ch.epfl.javions.Preconditions;
import javafx.beans.property.*;



import static ch.epfl.javions.Math2.clamp;

/**
 * Cette classe représente les paramètres de la portion de carte visible dans l'interface graphique
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class MapParameters {
    /**
     * le niveau de zoom maximal
     */
    public final static int MAX_ZOOM = 19;
    /**
     * le niveau de zoom minimal
     */
    public final static int MIN_ZOOM = 6;
    private final IntegerProperty zoom;
    private final DoubleProperty minX;
    private final DoubleProperty minY;


    /**
     * Construit un MapParameters avec le niveau de zoom et les coordonnées x et y du coin supérieur gauche de la carte
     * @param zoom int, le niveau de zoom
     * @param minX double, la coordonnée x du coin supérieur gauche de la portion de carte visible
     * @param minY double, la coordonnée y du coin supérieur gauche de la portion de carte visible
     * @throws IllegalArgumentException si le niveau de zoom est inférieur à 6 ou supérieur à 19
     */
    public MapParameters(int zoom, double  minX, double minY){
    Preconditions.checkArgument(zoom<= MAX_ZOOM && zoom >= MIN_ZOOM);
    this.zoom=new SimpleIntegerProperty(zoom);
    this.minX=new SimpleDoubleProperty(minX);
    this.minY=new SimpleDoubleProperty(minY);
    }

    /**
     * retourne la propriété zoom
     * @return ReadOnlyIntegerProperty, la propriété du zoom
     */
    public ReadOnlyIntegerProperty zoomProperty(){
        return zoom;
    }
    /**
     * retourne la propriété minX
     * @return ReadOnlyDoubleProperty, la propriété de la coordonnée x du coin supérieur gauche
     * de la portion de carte visible
     */
    public ReadOnlyDoubleProperty minXProperty(){
        return minX;
    }
    /**
     * retourne la propriété minY
     * @return ReadOnlyDoubleProperty, la propriété de la coordonnée y du coin supérieur gauche
     * de la portion de carte visible
     */
    public ReadOnlyDoubleProperty minYProperty(){
        return minY;
    }
    /**
     * retourne le niveau de zoom
     * @return int, le niveau de zoom
     */
    public int getZoom(){
        return zoom.get();
    }
    /**
     * retourne la coordonnée x du coin supérieur gauche de la portion de carte visible
     * @return double, la coordonnée x du coin supérieur gauche de la portion de carte visible
     */
    public double getMinX(){
        return minX.get();
    }
    /**
     * retourne la coordonnée y du coin supérieur gauche de la portion de carte visible
     * @return double, la coordonnée y du coin supérieur gauche de la portion de carte visible
     */
    public double getMinY(){
        return minY.get();
    }
    /**
     * translate les coordonnées minX et minY du coin supérieur gauche de la portion de carte visible de x et y
     */
    public void scroll(double x, double y){
        minX.set(getMinX()+x);
        minY.set(getMinY()+y);
    }
    /**
     * change le niveau de zoom de delta et adapte les coordonnées minX et minY
     * du coin supérieur gauche de la portion de carte visible d'un facteur correspondant
     * @param delta int, le changement de niveau de zoom
     * @throws IllegalArgumentException si le niveau de zoom est inférieur à 6 ou supérieur à 19
     */
    public void changeZoomLevel(int delta){
        int clamp = clamp(MIN_ZOOM,getZoom()+delta,MAX_ZOOM);
        // utilisations de scabl pour gagner en vitesse comparé à Math.pow
        double factor = Math.scalb(1f, clamp-getZoom());
        minX.set(getMinX()*factor);
        minY.set(getMinY()*factor);
        this.zoom.set(getZoom() + delta);
    }
}
