package ch.epfl.javions.gui;

import ch.epfl.javions.Units;
import ch.epfl.javions.WebMercator;
import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.AircraftDescription;
import ch.epfl.javions.aircraft.AircraftTypeDesignator;
import ch.epfl.javions.aircraft.WakeTurbulenceCategory;
import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static javafx.scene.paint.CycleMethod.NO_CYCLE;

/**
 * classe qui représente les avions sur la carte
 * @Author Mateo Thonet (364160)
 * @Author Lancelot Charvillat (361694)
 */
public final class AircraftController {


    private final MapParameters mapParameters;
    private final ObservableSet<ObservableAircraftState> aeronefStates;

    private final ObjectProperty<ObservableAircraftState> selectedAeronef;
    private Pane pane ;
    private static final String ICON_NAME="aircraft";
    private static final String TRAJECTORY_NAME="trajectory";
    private static final String LABEL_NAME="label";
    private static final String PANE_SHEET_PATH="aircraft.css";
    private static final String UNKNOWN_DATA = "";
    private static final String UNKNOWN_SPEED = "?";
    private static final String NEW_LINE = "\n";
    private final static String EN_SPACE = "\u2002";
    private static final String IDENTIFICATION_LABEL=NEW_LINE + "%s km/h" + EN_SPACE + "%s mètres";
    private static final int HIGHEST_ALTITUDE = 12000;
    private final static double RECTANGLE_OPACITY = 0.5;
    private final static double CUBIC_ROOT = 1.0/3.0;
    private final static int LABEL_ZOOM_THRESHOLD = 11;
    private final static int RECTANGLE_LAYOUT_ADJUST = 4;
    private final static int START_INDEX = 0;
    private final static int OFFSET_STOP1 = 0;
    private final static int OFFSET_STOP2 = 1;
    private final static int GRADIENT_START_X = 0;
    private final static int GRADIENT_START_Y = 0;
    private final static int GRADIENT_END_X = 1;
    private final static int GRADIENT_END_Y = 0;
    private final static double NO_ROTATION = 0.0;

    /**
     * Constructeur de AircraftController qui initialise les attributs de la classe et
     * crée le panneau qui contient les avions et ajoute un listener sur la liste des états des avions
     * pour ajouter les avions à la carte et les mettre à jour
     * @param mapParameters MapParameters, paramètres de la carte
     * @param aeronefStates ObservableSet<ObservableAircraftState>, liste des états des avions
     * @param selectedAeronef ObjectProperty<ObservableAircraftState>, l'avion sélectionné
     */
    public AircraftController(MapParameters mapParameters,
                              ObservableSet<ObservableAircraftState> aeronefStates,
                              ObjectProperty<ObservableAircraftState> selectedAeronef){
        this.mapParameters = Objects.requireNonNull(mapParameters);
        this.aeronefStates = Objects.requireNonNull(aeronefStates);
        createPane();
        addListeners();
        this.selectedAeronef=selectedAeronef;
    }
    /**
     * retourne le panneau sur lequel les aéronefs sont affichés
     * @return le panneau sur lequel les aéronefs sont affichés
     */
    public Pane pane(){
        return pane;
    }
    /*
    crée le pane qui contient les avions et ajoute la feuille de style
     */
    private void createPane(){
        pane=new Pane();
        pane.getStylesheets().add(PANE_SHEET_PATH);
        pane.setPickOnBounds(false);
    }
    /*
    ajoute un listener sur la liste des états des avions pour ajouter les avions à la carte et les mettre à jour
     */
    private void addListeners (){
        aeronefStates.addListener((SetChangeListener<ObservableAircraftState>)
                change -> {
                    if(change.wasAdded()){
                        addAircraft(change.getElementAdded());
                    }
                    else if(change.wasRemoved()) {
                        pane.getChildren().removeIf(group ->
                                group.getId().equals(change.getElementRemoved().getIcaoAddress().string()));
                    }
                });
    }
    /*
    ajoute le groupe d'un aéronef "annoté" au pannneau
     */
    private void addAircraft(ObservableAircraftState aircraft){
        Group iconAndLabelGroup=new Group(icon(aircraft),label(aircraft));
        setPosition(iconAndLabelGroup,aircraft);
        Group stateGroup = stateGroup(aircraft,iconAndLabelGroup, trajectory(aircraft));
        pane.getChildren().add(stateGroup);
    }
    /*
    positionne le groupe contenant l'icone et l'étiquette sur la carte
     */
    private void setPosition(Group group, ObservableAircraftState aircraft){
        group.layoutXProperty().bind(Bindings.createDoubleBinding(()->
                        WebMercator.x(mapParameters.getZoom(),
                                      aircraft.getPosition().longitude())- mapParameters.getMinX(),
                                      aircraft.positionProperty(),
                                      mapParameters.zoomProperty(),
                                      mapParameters.minXProperty()));
        group.layoutYProperty().bind(Bindings.createDoubleBinding(()->
                        WebMercator.y(mapParameters.getZoom(),
                                      aircraft.getPosition().latitude())- mapParameters.getMinY(),
                                      aircraft.positionProperty(),
                                      mapParameters.zoomProperty(),
                                      mapParameters.minYProperty()));
    }

    /*
    crée le groupe d'état qui contient ceux de l'étiquette et de l'icone de l'avion et de sa trajectoire
     */
    private Group stateGroup(ObservableAircraftState aircraft, Group iconAndLabelGroup, Group trajectory){
        Group stateGroup=new Group();
        stateGroup.getChildren().addAll(iconAndLabelGroup,trajectory);
        stateGroup.viewOrderProperty().bind(aircraft.altitudeProperty().negate());
        stateGroup.setId(aircraft.getIcaoAddress().string());
        return stateGroup;
    }
    /*
    crée l'icone de l'avion
     */
    private SVGPath icon(ObservableAircraftState aircraft){
        SVGPath iconSvgPath=new SVGPath();
        iconSvgPath.setOnMousePressed(e -> selectedAeronef.set(aircraft));
        iconSvgPath.getStyleClass().add(ICON_NAME);
        SimpleObjectProperty<AircraftIcon> icon= new SimpleObjectProperty<>();
        AircraftData data=aircraft.getData();

        // set l'icone en fonction des données de l'avion

        if(data!=null){
            icon.set(AircraftIcon.iconFor( data.typeDesignator(),
                    data.description(),
                    aircraft.getCategory(),
                    data.wakeTurbulenceCategory()));
            }
        else{
            icon.set(AircraftIcon.iconFor( new AircraftTypeDesignator(UNKNOWN_DATA),
                    new AircraftDescription(UNKNOWN_DATA),
                    aircraft.getCategory(),
                    WakeTurbulenceCategory.UNKNOWN));
        }
        // set la couleur de l'icone en fonction de l'altitude de l'avion
        iconSvgPath.fillProperty().bind(Bindings.createObjectBinding(()->
                ColorRamp.PLASMA.at(colorValue(aircraft.getAltitude())), aircraft.altitudeProperty()));

        // set la forme de l'icone dans le svgPath
        iconSvgPath.contentProperty().bind(Bindings.createStringBinding(() ->
                icon.get().svgPath()) );

        // set la rotation de l'icone en fonction de la direction de l'avion
        iconSvgPath.rotateProperty().bind(Bindings.createDoubleBinding(() ->
                        icon.get().canRotate()
                                ? Units.convertTo(aircraft.getTrackOrHeading(), Units.Angle.DEGREE)
                                : NO_ROTATION
                ,aircraft.TrackOrHeadingProperty()));
        return iconSvgPath;
    }
    /*
    crée l'étiquette de l'avion
     */
    private Group label(ObservableAircraftState aircraft){
        Group label = new Group();
        Text t = new Text();
        Rectangle r = new Rectangle();
        label.getChildren().addAll(r, t);
        label.getStyleClass().add(LABEL_NAME);

        // set la visibilité de l'étiquette en fonction du zoom et de l'avion sélectionné
        label.visibleProperty().bind(mapParameters.zoomProperty().greaterThan(LABEL_ZOOM_THRESHOLD).
                                or(selectedAeronef.isEqualTo(aircraft)));

        r.widthProperty().bind(
                t.layoutBoundsProperty().map(b -> b.getWidth() + RECTANGLE_LAYOUT_ADJUST));
        r.heightProperty().bind(
                t.layoutBoundsProperty().map(b -> b.getHeight() + RECTANGLE_LAYOUT_ADJUST));
        r.setOpacity(RECTANGLE_OPACITY);

       //MCK

        // set le texte de l'étiquette en fonction de la vitesse et de l'altitude de l'avion
        t.textProperty().bind(Bindings.createStringBinding(() ->
                        String.format(aircraftIdentification(aircraft),
                                Double.isNaN(aircraft.getVelocity()) ? UNKNOWN_SPEED :
                                        velocity(aircraft.getVelocity()),
                                altitude(aircraft)),
                                aircraft.velocityProperty(),
                                aircraft.altitudeProperty()));
        return label;
    }
    /*
    ajoute l'identifiant de l'avion à l'étiquette en fonction de ses données
     */
    private String aircraftIdentification(ObservableAircraftState aircraft){
        AircraftData data=aircraft.getData();
        if (data != null)
            return data.registration().string()+IDENTIFICATION_LABEL;
        if (aircraft.getCallSign() != null)
            return aircraft.getCallSign().string()+IDENTIFICATION_LABEL;
        return aircraft.getIcaoAddress().string()+IDENTIFICATION_LABEL;
    }
    /*
    la vitesse en km/h arrondie à l'entier le plus proche
     */
    private int velocity(double velocity){
        return (int) Math.rint(Units.convertTo(velocity,Units.Speed.KILOMETER_PER_HOUR));
    }
    /*
    l'altitude en m arrondie à l'entier le plus proche
     */
    private int altitude(ObservableAircraftState aircraft){
        return (int) Math.rint(aircraft.altitudeProperty().get());
    }
    /*
    crée le groupe de la trajectoire de l'avion
     */
    private Group trajectory(ObservableAircraftState aircraft){
        Group trajectory = new Group();
        trajectory.getStyleClass().add(TRAJECTORY_NAME);
        trajectory.visibleProperty().bind(selectedAeronef.isEqualTo(aircraft));
        trajectory.layoutXProperty().bind(mapParameters.minXProperty().negate());
        trajectory.layoutYProperty().bind(mapParameters.minYProperty().negate());

        // ajoute les auditeurs pour redessiner la trajectoire en fonction du zoom et de la trajectoire de l'avion
        InvalidationListener listener =
                c -> drawTrajectory(mapParameters.getZoom(), aircraft, trajectory);

        // ajoute les auditeurs pour redessiner la trajectoire en fonction de la visibilité de l'avion
        trajectory.visibleProperty().addListener(l -> {
            if(trajectory.isVisible()) {
                drawTrajectory(mapParameters.getZoom(), aircraft, trajectory);
                aircraft.getTrajectory().addListener(listener);
                mapParameters.zoomProperty().addListener(listener);
            }
            else {
                trajectory.getChildren().clear();
                aircraft.getTrajectory().removeListener(listener);
                mapParameters.zoomProperty().removeListener(listener);
            }});
        return trajectory;
    }
    /*
    dessine la trajectoire de l'avion
     */
    private void drawTrajectory(int zoom, ObservableAircraftState aircraft, Group trajectory){
        trajectory.getChildren().clear();
        List<ObservableAircraftState.AirbornePos> pos = aircraft.getTrajectory();
        List<Line> lines = new ArrayList<>();

        // crée les lignes de la trajectoire
        if (!pos.isEmpty()) {
            ObservableAircraftState.AirbornePos last = pos.get(START_INDEX);
            double xStart = WebMercator.x(zoom, last.position().longitude());
            double yStart = WebMercator.y(zoom, last.position().latitude());
            for (int i = 1; i < pos.size(); i++) {
                ObservableAircraftState.AirbornePos next = pos.get(i);
                double xEnd = WebMercator.x(zoom, next.position().longitude());
                double yEnd = WebMercator.y(zoom, next.position().latitude());
                Line line = new Line(xStart, yStart, xEnd, yEnd);
                if (last.altitude() == next.altitude())
                    line.setStroke(ColorRamp.PLASMA.at(colorValue(last.altitude())));
                else {
                    Stop s1 = new Stop(OFFSET_STOP1, ColorRamp.PLASMA.at(colorValue(last.altitude())));
                    Stop s2 = new Stop(OFFSET_STOP2, ColorRamp.PLASMA.at(colorValue(next.altitude())));
                    LinearGradient gradient =
                            new LinearGradient(GRADIENT_START_X, GRADIENT_START_Y, GRADIENT_END_X, GRADIENT_END_Y,
                                    true, NO_CYCLE, s1, s2);
                    line.setStroke(gradient);
                }
                last = next;
                lines.add(line);
                xStart = xEnd;
                yStart = yEnd;
            }
        }
        // ajoute les lignes à la trajectoire
        trajectory.getChildren().addAll(lines);
    }
    /*
    calcule la valeur de la couleur en fonction de l'altitude
     */
    private double colorValue(double altitude){
        return Math.pow(altitude/HIGHEST_ALTITUDE,CUBIC_ROOT);
    }
}

