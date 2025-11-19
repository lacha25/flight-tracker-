package ch.epfl.javions.gui;

import ch.epfl.javions.GeoPos;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;


import java.io.IOException;
import java.util.Objects;

import static ch.epfl.javions.WebMercator.x;
import static ch.epfl.javions.WebMercator.y;

/**
 * Cette classe représente le contrôleur de la carte de base.
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */

public final class BaseMapController {
    private final TileManager manager;
    private final MapParameters parameters;
    private final Pane pane;
    private final Canvas canvas;
    private final GraphicsContext context;
    private final static int TILE_SZE = 256;
    private boolean redrawNeeded;
    private final static int UPPER_CORNER = 0;
    private final static int NULL_ZOOMDELTA = 0;
    private final static int CURRENT_TIME_ADDER = 200;
    private final static int DIVIDER = 2;
    /**
     * Constructeur de la classe BaseMapController.
     * @param manager, TileManager, le gestionnaire de tuiles
     * @param parameters, MapParameters, les paramètres de la carte
     * @throws NullPointerException si l'un des paramètres est null
     */
    public BaseMapController(TileManager manager, MapParameters parameters){
        this.manager= Objects.requireNonNull(manager);
        this.parameters= Objects.requireNonNull(parameters);
        this.pane= new Pane();
        this.canvas = new Canvas();
        this.context = canvas.getGraphicsContext2D();
        setUpPane();
        addListeners();
        mouseEvents();
    }

    /**
     * Retourne le panneau de la carte
     * @return pane, Pane, le pane de la carte
     */
    public Pane pane(){
        return pane;
    }

    /**
     * Centre la carte sur les coordonnées données
     */
    public void centerOn(GeoPos coords){
        parameters.scroll(
                x(parameters.getZoom(),coords.longitude())-parameters.getMinX() - canvas.getWidth()/ DIVIDER,
                y(parameters.getZoom(),coords.latitude())-parameters.getMinY() - canvas.getHeight()/ DIVIDER);
    }


    /* Redessine la carte si redrawNeeded est vrai
     */
    private void redrawIfNeeded() {
        if (!redrawNeeded) return;
        redrawNeeded = false;
        context.clearRect(UPPER_CORNER, UPPER_CORNER, canvas.getWidth(), canvas.getHeight());
        int tilesX = (int)(parameters.getMinX()/TILE_SZE);
        int tilesY = (int) (parameters.getMinY()/TILE_SZE);
        int tilesXMax = (int)((canvas.getWidth() + parameters.getMinX())/TILE_SZE);
        int tilesYMax = (int)((canvas.getHeight() + parameters.getMinY())/TILE_SZE);
        // On parcourt les tuiles qui sont dans le rectangle visible et on les dessine
        for (int i = tilesX ; i<=tilesXMax; i++){
            for (int j = tilesY ; j<=tilesYMax; j++){
                if(TileManager.TileId.isValid(parameters.getZoom(), i, j)){
                    TileManager.TileId tileId = new TileManager.TileId(parameters.getZoom(), i, j);
                    try {
                        context.drawImage(
                                manager.imageForTileAt(tileId),
                                i*TILE_SZE-parameters.getMinX(),
                                j*TILE_SZE-parameters.getMinY());
                    }
                    catch(IOException ignored){}
                }
            }
        }
    }
    /* Redessine la carte au prochain pulse
     */
    private void redrawOnNextPulse() {
        redrawNeeded = true;
        Platform.requestNextPulse();
    }
    /* Met en place le panneau de la carte
     */
    private void setUpPane(){
        pane.getChildren().add(canvas);
        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());
    }
    /* Gère les événements de la souris
     */
    private void mouseEvents(){
        ObjectProperty<Point2D> point = new SimpleObjectProperty<>();
        LongProperty minScrollTime = new SimpleLongProperty();
        pane.setOnScroll(e -> {
            int zoomDelta = (int) Math.signum(e.getDeltaY());
            if (zoomDelta == NULL_ZOOMDELTA) return;
            long currentTime = System.currentTimeMillis();
            if (currentTime < minScrollTime.get()) return;
            minScrollTime.set(currentTime + CURRENT_TIME_ADDER);
            parameters.scroll(e.getX(), e.getY());
            parameters.changeZoomLevel(zoomDelta);
            parameters.scroll(-e.getX(), -e.getY());
        });
        pane.setOnMousePressed(e -> {
            point.set(new Point2D(e.getX(), e.getY()));
        });
        pane.setOnMouseDragged(e2 -> {
            point.set(new Point2D(point.get().getX(), point.get().getY()).subtract(e2.getX(), e2.getY()));
            parameters.scroll(point.get().getX(), point.get().getY());
            point.set(new Point2D(e2.getX(), e2.getY()));
        });
        pane.setOnMouseReleased(e -> point.set(null));
    }
    /* Ajoute les listeners
     */
    private void addListeners(){
        canvas.sceneProperty().addListener((p, oldS, newS) -> {
            assert oldS == null;
            newS.addPreLayoutPulseListener(this::redrawIfNeeded);
        });
        // redessine la carte au prochain pulse si une des propriétés change
        canvas.widthProperty().addListener(n -> redrawOnNextPulse());
        canvas.heightProperty().addListener(n -> redrawOnNextPulse());
        parameters.minXProperty().addListener(n -> redrawOnNextPulse());
        parameters.minYProperty().addListener(n -> redrawOnNextPulse());
        parameters.zoomProperty().addListener(n -> {redrawOnNextPulse();});
    }

}
