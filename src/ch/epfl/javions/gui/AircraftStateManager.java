package ch.epfl.javions.gui;

import ch.epfl.javions.adsb.AircraftStateAccumulator;
import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.aircraft.IcaoAddress;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;

import java.io.IOException;
import java.util.Map;

/**
 *Gère les états des avions et les met à jour
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 *
 */
public final class AircraftStateManager {

    private final Map<IcaoAddress,AircraftStateAccumulator<ObservableAircraftState>> recentAeronefs;
    private final ObservableSet<ObservableAircraftState> aeronefsKnownPositions;
    private final ObservableSet<ObservableAircraftState> aeronefsKnownPositionsUnmodifiable;
    private final AircraftDatabase dataBase;
    private long lastMessageTimeStampNs;
    private final  static long  ONE_MINUTE_IN_NS= (long)6e10;

    /**
     * Constructeur de AircraftStateManager qui initialise les attributs de la classe
     * @param dataBase base de données des avions
     */
    public AircraftStateManager(AircraftDatabase dataBase){
        recentAeronefs=new java.util.HashMap<>();
        aeronefsKnownPositions= FXCollections.observableSet();
        aeronefsKnownPositionsUnmodifiable=FXCollections.unmodifiableObservableSet(aeronefsKnownPositions);
        this.dataBase = dataBase;
    }

    /**
     * retourne la liste des états des avions
     * @return la liste des états des avions
     */
    public ObservableSet<ObservableAircraftState> states(){
        return aeronefsKnownPositionsUnmodifiable;
    }

    /**
     * met à jour les états des avions avec le message passé en parametre
     * @param message message qui permet de mettre à jour les états des avions
     * @throws IOException si le message n'est pas valide
     */
    public void updateWithMessage(Message message) throws IOException {
        IcaoAddress icaoAddress = message.icaoAddress();
        if(!recentAeronefs.containsKey(icaoAddress)){
            recentAeronefs.put(icaoAddress, new AircraftStateAccumulator<>(
                    new ObservableAircraftState(icaoAddress, dataBase.get(icaoAddress))));
        }
        recentAeronefs.get(icaoAddress).update(message);
        ObservableAircraftState state =recentAeronefs.get(icaoAddress).stateSetter();
        if(state.getPosition()!=null){
            aeronefsKnownPositions.add(state);
        }
        lastMessageTimeStampNs=message.timeStampNs();
    }

    /**
     * supprime les états des avions qui n'ont pas été mis à jour depuis plus d'une minute
     */
    public void purge(){
        aeronefsKnownPositions.removeIf(state -> lastMessageTimeStampNs - state.getLastMessageTimeStampNs()
                >= ONE_MINUTE_IN_NS);
       recentAeronefs.values().removeIf(stateAccumulator -> lastMessageTimeStampNs - stateAccumulator.stateSetter()
               .getLastMessageTimeStampNs()
               >= ONE_MINUTE_IN_NS);
    }
}