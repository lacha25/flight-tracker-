package ch.epfl.javions.gui;
import ch.epfl.javions.Units;
import ch.epfl.javions.adsb.CallSign;
import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.AircraftDescription;
import ch.epfl.javions.aircraft.AircraftRegistration;
import ch.epfl.javions.aircraft.AircraftTypeDesignator;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleExpression;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import static javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY_SUBSEQUENT_COLUMNS;
/**
 * Classe qui affiche l'état des avions dans un tableau
 * @author lancelot (361694)
 * @author Mateo (364160)
 */
public final class AircraftTableController {

    private static final String COLUMN_STYLE = "numeric";
    private static final String NULL_STRING = "";
    private static final String STYLE_SHEET = "table.css";
    private final ObjectProperty<ObservableAircraftState> selectedAircraft;
    private static final int POSITION_DIGITS = 4;
    private static final int OTHERS_DIGITS = 0;
    private static final int CLICK_COUNT_NUMBER = 2;
    private static final int PREF_WIDTH_OACI = 60;
    private static final int PREF_WIDTH_IND_AND_DES = 70;
    private static final int PREF_WIDTH_IMMATRICULATION = 90;
    private static final int PREF_WIDTH_MODELE = 230;
    private static final int PREF_WIDTH_TYPE = 50;
    private static final int PREF_WIDTH_NUMERIC = 85;
    private static final String INDICATIF = "Indicatif";
    private static final String OACI = "OACI";
    private static final String IMMATRICULATION = "Immatriculation";
    private static final String MODELE = "Modèle";
    private static final String TYPE = "Type";
    private static final String DESCRIPTION = "Description";
    private static final String LONGITUDE = "Longitude°";
    private static final String LATITUDE = "Latitude°";
    private static final String ALTITUDE = "Altitude (m)";
    private static final String VITESSE = "Vitesse (km/h)";
    private final TableView<ObservableAircraftState> table;
    private  Consumer<ObservableAircraftState> consumer;

    /**
     * Constructeur de AircraftTableController qui initialise le tableau avec toutes ses colonnes
     * et rajoute des auditeurs sur les attributs de la classe pour que le tableau soit mis a jour en cas de
     * modification ou changement d'avion selectionné
     * @param accumulator ensemble des états des avions
     * @param selectedAircraft avion selectionné
     * @throws NullPointerException si l'ensemble des états des avions est null
     * @throws NullPointerException si l'avion selectionné est null
     * @throws ParseException si la conversion de la vitesse en km/h échoue
     */
    public AircraftTableController(ObservableSet<ObservableAircraftState> accumulator,
                                   ObjectProperty<ObservableAircraftState> selectedAircraft) {

        ObservableSet<ObservableAircraftState> accumulator1 = Objects.requireNonNull(accumulator);
        this.selectedAircraft = selectedAircraft;
        this.table = new TableView<>();
        setUpTable();
        //auditeur pour la mise a jour du tableau
        accumulator1.addListener((SetChangeListener<ObservableAircraftState>)
                change -> {
                    if (change.wasAdded()) {
                        table.getItems().add(change.getElementAdded());
                        table.sort();
                    } else if (change.wasRemoved()) {
                        table.getItems().removeIf(state -> state.getIcaoAddress().string()
                                .equals(change.getElementRemoved().getIcaoAddress().string()));}
                });
        //auditeur pour la mise a jour de l'avion selectionné
        this.selectedAircraft.addListener((observable, oldValue, newValue) -> {
                if (newValue != null && !newValue.equals(table.getSelectionModel().getSelectedItem())) {
                    table.getSelectionModel().select(newValue);
                    table.scrollTo(newValue);
                }
        });
        //auditeur pour la mise a jour de l'avion selectionné en cas de selection d'un état dans le tableau
        table.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) this.selectedAircraft.setValue(newValue);
        });
    }
    /**
     * Retourne le tableau
     * @return le tableau
     */
    public TableView<ObservableAircraftState> pane() {return table;}
    /**
     *  change le consumer de l'auditeur du double click
     * @param consumer consumer qui accepte un état
     */
    public void setOnDoubleClick(Consumer<ObservableAircraftState> consumer) {
    this.consumer= consumer;
    }

//création des colonnes de chaines de charactères et numeriques
    private void setUpTable() {
        table.getStylesheets().add(STYLE_SHEET);
        table.setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY_SUBSEQUENT_COLUMNS);
        table.setTableMenuButtonVisible(true);
        table.setOnMouseClicked(e -> {
            if (consumer!=null && e.getClickCount() == CLICK_COUNT_NUMBER && MouseButton.PRIMARY == e.getButton()) {
                consumer.accept(table.getSelectionModel().getSelectedItem() == null ? null
                        : table.getSelectionModel().getSelectedItem());
            }
        });
        table.getColumns().setAll(List.of(
//---------------------------création des colonnes de chaines de charactères --------------------------------------\\

        createColumn(OACI, state -> new ReadOnlyObjectWrapper<>(state.getIcaoAddress().string()),PREF_WIDTH_OACI),
        createColumn(INDICATIF, state -> state.callSignProperty().map(CallSign::string), PREF_WIDTH_IND_AND_DES),
        createColumn(IMMATRICULATION, state -> new ReadOnlyObjectWrapper<>(state.getData())
                .map(AircraftData::registration).map(AircraftRegistration::string),PREF_WIDTH_IMMATRICULATION),
        createColumn(MODELE, state -> new ReadOnlyObjectWrapper<>(state.getData())
                .map(AircraftData::model), PREF_WIDTH_MODELE),
        createColumn(TYPE, state -> new ReadOnlyObjectWrapper<>(state.getData())
                .map(AircraftData::typeDesignator).map(AircraftTypeDesignator::string), PREF_WIDTH_TYPE),
        createColumn(DESCRIPTION, state -> new ReadOnlyObjectWrapper<>(state.getData())
                .map(AircraftData::description).map(AircraftDescription::string), PREF_WIDTH_IND_AND_DES),

//-------------------------------création des colonnes numeriques -----------------------------------------------\\

        createColumn(LONGITUDE, state -> Bindings.createDoubleBinding(() -> state.positionProperty().get().longitude()
                        ,state.positionProperty()),POSITION_DIGITS,Units.Angle.DEGREE),
        createColumn(LATITUDE, state -> Bindings.createDoubleBinding(() -> state.positionProperty().get().latitude()
                        ,state.positionProperty()),POSITION_DIGITS,Units.Angle.DEGREE),
        createColumn(ALTITUDE, ObservableAircraftState::altitudeProperty,OTHERS_DIGITS,Units.Length.METER),
        createColumn(VITESSE, ObservableAircraftState::velocityProperty,OTHERS_DIGITS,Units.Speed.KILOMETER_PER_HOUR)));
    }
    //-------------------------------méthodes secondaires -----------------------------------------------\\
    private TableColumn<ObservableAircraftState, String>  createColumn(String title,
                                    Function<ObservableAircraftState,ObservableValue<String>> format,
                                    int prefWidth){
        TableColumn<ObservableAircraftState, String> tableColumn  = new TableColumn<>(title);
        tableColumn.setPrefWidth(prefWidth);
        tableColumn.setCellValueFactory(f -> format.apply(f.getValue()));
        return tableColumn;
    }
    private TableColumn<ObservableAircraftState, String>  createColumn(String title,
                                     Function<ObservableAircraftState,DoubleExpression> format,
                                     int digits,double unit ) {
        TableColumn<ObservableAircraftState, String> tableColumn  = new TableColumn<>(title);
        tableColumn.setPrefWidth(PREF_WIDTH_NUMERIC);
        tableColumn.getStyleClass().add(COLUMN_STYLE);
        tableColumn.setComparator(this::comparator);
        NumberFormat numberFormat = NumberFormat.getInstance();
        numberFormat.setMaximumFractionDigits(digits);
        numberFormat.setMinimumFractionDigits(digits);
         tableColumn.setCellValueFactory(cell ->  format.apply(cell.getValue()).map(a ->Double.isNaN(a.doubleValue())
                ? NULL_STRING : numberFormat.format(Units.convertTo( (double) a, unit))));
        return tableColumn;
    }
    private int comparator (String s1,String s2){
        if (s1.isEmpty() || s2.isEmpty()) return s1.compareTo(s2);
        Number firstNumber=0,secondNumber=0;
        try {
            firstNumber= NumberFormat.getInstance().parse(s1);
            secondNumber=NumberFormat.getInstance().parse(s2);
        } catch (ParseException ignored) {}
        return Double.compare(firstNumber.doubleValue(),secondNumber.doubleValue());
    }
}
