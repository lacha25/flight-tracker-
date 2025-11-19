package ch.epfl.javions.gui;
import ch.epfl.javions.GeoPos;
import ch.epfl.javions.adsb.AircraftStateSetter;
import ch.epfl.javions.adsb.CallSign;
import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.IcaoAddress;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Objects;

/**
 * Classe qui permet de gérer les états des avions et de les mettre à jour
 * @Author: Mateo Thonet (364160)
 * @Author: Lancelot Charvillat (361694)
 */
public final class ObservableAircraftState implements AircraftStateSetter {
    private final LongProperty timeStampNs;
    private final IntegerProperty category;
    private final SimpleObjectProperty<CallSign> callSign;
    private final SimpleObjectProperty<GeoPos> position;
    private final DoubleProperty altitude;
    private final DoubleProperty  velocity;
    private final DoubleProperty  trackOrHeading;
    private final ObservableList<AirbornePos> trajectoryModifiable;
    private final ObservableList<AirbornePos>trajectory;
    private long lastTimeStampNs;
    private final IcaoAddress icaoAddress;
    private final AircraftData data;

    /**
     * Constructeur de ObservableAircraftState qui initialise les attributs de la classe
     * @param address adresse de l'avion
     * @param data données de l'avion
     */
    public ObservableAircraftState(IcaoAddress address, AircraftData data){
    this.data=data;
    this.timeStampNs= new SimpleLongProperty();
    this.category= new SimpleIntegerProperty();
    this.trackOrHeading= new SimpleDoubleProperty();
    this.altitude= new SimpleDoubleProperty(Double.NaN);
    this.velocity= new SimpleDoubleProperty(Double.NaN);
    this.callSign= new SimpleObjectProperty<>();
    this.icaoAddress= Objects.requireNonNull(address);
    this.position=new SimpleObjectProperty<>();
    trajectoryModifiable= FXCollections.observableArrayList();
        trajectory=FXCollections.unmodifiableObservableList(trajectoryModifiable);

    }

    /**
    *  retourne l'etat de l'avion
     * @return l'etat de l'avion
     */
    public AircraftData getData(){return data;}

    /**
     * retourne l'adresse de l'avion
     * @return l'adresse de l'avion
    */
    public IcaoAddress getIcaoAddress(){
        return icaoAddress;
    }

    /**
     * change l'horodotage du dernier message recu
     * @param timeStampNs horodotage du dernier message recu
     */

    @Override
    public void setLastMessageTimeStampNs(long timeStampNs) {
        this.timeStampNs.set(timeStampNs);
    }

    /**
     * retourne l'horodotage du dernier message recu
     * @return l'horodotage du dernier message recu
     */
    public long getLastMessageTimeStampNs() {
        return timeStampNs.get();
    }

    /**
     * retourne la propriété de l'horodotage du dernier message recu
     * @return la propriété de l'horodotage du dernier message recu
     */
    public ReadOnlyLongProperty lastMessageTimeStampNsProperty(){
        return timeStampNs;
    }

    /**
     * change la catégorie de l'avion
     * @param category catégorie de l'avion
     */
    @Override
    public void setCategory(int category) {
        this.category.setValue(category);
    }

    /**
     * retourne la catégorie de l'avion
     * @return la catégorie de l'avion
     */
    public int getCategory() {return category.get();}

    /**
     *  retourne la propriété de la catégorie de l'avion
     * @return la propriété de la catégorie de l'avion
     */
    public ReadOnlyIntegerProperty categoryProperty(){
        return category;
    }

    /**
     *  change le callSign de l'avion
     * @param callSign callSign de l'avion
     */
    @Override
    public void setCallSign(CallSign callSign) {
        this.callSign.set(callSign);
    }

    /**
     * retourne le callSign de l'avion
     * @return le callSign de l'avion
     */
    public CallSign getCallSign() {
        return callSign.get();
    }

    /**
     * retourne la propriété du callSign de l'avion
     * @return la propriété du callSign de l'avion
     */
    public ReadOnlyObjectProperty<CallSign> callSignProperty(){
        return callSign;
    }

    /**
     * change la position de l'avion
     * @param position position de l'avion
     */
    @Override
    public void setPosition(GeoPos position) {
        this.position.set(position);
        if(!Double.isNaN(getAltitude())){
            setTrajectoryModifiable();
        }
    }

    /**
     * renvoie la position de l'avion
     * @return la position de l'avion
     */
 public ReadOnlyObjectProperty<GeoPos> positionProperty(){
     return position;

 }

    /**
     * renvoie la position de l'avion
     * @return la position de l'avion
     */
    public GeoPos getPosition() {
        return position.get();
    }

    /**
     * change l'alitude de l'avion et met à jour la trajectoire
     * @param altitude altitude de l'avion
     */
    @Override
    public void setAltitude(double altitude) {
        this.altitude.set(altitude);
        if(position.get()!=null){
            if(trajectoryModifiable.isEmpty()){
                setTrajectoryModifiable();
            }
            else if(lastTimeStampNs==timeStampNs.get()){
            trajectoryModifiable.remove(trajectoryModifiable.size()-1);
            setTrajectoryModifiable();
            }
    }
    }

    /**
     * renvoie l'altitude de l'avion
     * @return l'altitude de l'avion
     */
    public double getAltitude() {
        return altitude.get();
    }
    /**
     * renvoie la propriété de l'altitude de l'avion
     * @return la propriété de l'altitude de l'avion
     */
    public ReadOnlyDoubleProperty altitudeProperty(){
        return altitude;
    }

    /**
     * change la vitesse de l'avion
     * @param velocity vitesse de l'avion
     */
    @Override
    public void setVelocity(double velocity) {
        this.velocity.set(velocity);
    }

    /**
     * renvoie la vitesse de l'avion
     * @return la vitesse de l'avion
     */
    public double getVelocity() {
        return velocity.get();
    }

    /**
     * renvoie la propriété de la vitesse de l'avion
     * @return  la propriété de la vitesse de l'avion
     */
    public ReadOnlyDoubleProperty velocityProperty(){
        return velocity;
    }

    /**
     * change le cap ou la direction de l'avion
     * @param trackOrHeading cap ou direction de l'avion
     */
    @Override
    public void setTrackOrHeading(double trackOrHeading) {
        this.trackOrHeading.set(trackOrHeading);
    }

    /**
     * renvoie le cap ou la direction de l'avion
     * @return le cap ou la direction de l'avion
     */
    public double getTrackOrHeading() {
        return trackOrHeading.get();
    }

    /**
     *  renvoie la propriété du cap ou de la direction de l'avion
     * @return la propriété du cap ou de la direction de l'avion
     */
    public ReadOnlyDoubleProperty TrackOrHeadingProperty(){
        return trackOrHeading;
    }

    /**
     * renvoie la trajectoire de l'avion
     * @return la trajectoire de l'avion
     */
    public ObservableList<AirbornePos> getTrajectory() {
        return trajectory;
    }

    /**
     * enregistre la position et l'altitude de l'avion pour la trajectoire
     * @param position position de l'avion
     * @param altitude altitude de l'avion
     */
    public record AirbornePos(GeoPos position, double altitude){
    }
    //enregistre la position et l'altitude de l'avion pour la trajectoire
    private void setTrajectoryModifiable(){
        trajectoryModifiable.add(new AirbornePos(
                position.get(),altitude.get()));
        lastTimeStampNs=timeStampNs.get();
    }
}
