package ch.epfl.javions.gui;

import ch.epfl.javions.ByteString;
import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.LongProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import javafx.stage.Stage;

import java.io.*;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

/**
 * Classe du programme principal
 * @author Mateo Thonet (364160)
 * @author Lancelot Charvillat (361694)
 */
public final class Main extends Application {
    private final static double TO_MILLI = 1e-6;
    private final static double TO_NANO = 1e9;
    private final static int ARG_INDEX = 0;
    private final static String DEFAULT_PATH = "tile-cache";
    private final static String DEFAULT_HOST = "tile.openstreetmap.org";
    private final static String DEFAULT_CLASS_RESSOURCE = "/aircraft.zip";
    private final static String TITLE = "Javions";
    private final static int DEFAULT_ZOOM = 8;
    private final static int DEFAULT_MINX = 33530;
    private final static int DEFAULT_MINY = 23070;
    private final static int STAGE_MIN_WIDTH = 800;
    private final static int STAGE_MIN_HEIGHT = 600;
    private final static int OFFSET = 0;

    /**
     * Méthode principale de la classe qui lance l'application
     * @param args String[], arguments du lancement
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Méthode qui lance l'application
     * @param primaryStage Stage, la scène principale de l'application
     * @throws URISyntaxException, s'il n'est pas possible d'accéder à une valeur de propriété de système requis ou que
     * la chaîne n'a pas pu être analysée comme une URI
     * supplier
     */
    @Override
    public void start(Stage primaryStage) throws URISyntaxException {

        long bootTime = System.nanoTime();
        Path tileCache = Path.of(DEFAULT_PATH);
        TileManager tm =
                new TileManager(tileCache, DEFAULT_HOST);
        MapParameters mp =
                new MapParameters(DEFAULT_ZOOM, DEFAULT_MINX, DEFAULT_MINY);
        BaseMapController bmc = new BaseMapController(tm,mp);
        URL u = getClass().getResource(DEFAULT_CLASS_RESSOURCE);
        assert u != null;
        Path p = Path.of(u.toURI());
        AircraftDatabase db = new AircraftDatabase(p.toString());
        AircraftStateManager asm = new AircraftStateManager(db);
        ObjectProperty<ObservableAircraftState> sap =
                new SimpleObjectProperty<>();
        AircraftController ac =
                new AircraftController(mp, asm.states(), sap);
        AircraftTableController atc =
                new AircraftTableController(asm.states(), sap);
        atc.setOnDoubleClick(s -> bmc.centerOn(s.getPosition()));
        StatusLineController slc = new StatusLineController();
        slc.aircraftCountProperty().bind(Bindings.size(asm.states()));

        setPrimaryStage(primaryStage).setScene(scene(bmc,ac,atc,slc));

        List<String> rawArgs = getParameters().getRaw();
        Queue<Message> queue = new ConcurrentLinkedQueue<>();
        List<Message> messages = new ArrayList<>();
        //if (!rawArgs.isEmpty()) readAllMessages(rawArgs.get(ARG_INDEX), messages);
        AdsbDemodulator demodulator;
        {
            try {
                demodulator = new AdsbDemodulator(System.in);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        Supplier<Message> s = rawArgs.isEmpty() ?
                readFromStandardInput(demodulator) : readFromFiles(messages, bootTime, rawArgs.get(ARG_INDEX));

        Thread thread = new Thread(
                () -> {
                    while(true) {
                        Message m = s.get();
                        if(m != null)
                            queue.add(m);
                    }
                }
        );

        thread.setDaemon(true);
        thread.start();
        animationTimer(queue, asm, slc).start();
    }
    /*
    Set la scène principale de l'application
     */
    private Stage setPrimaryStage(Stage primaryStage){
        primaryStage.setTitle(TITLE);
        primaryStage.setMinWidth(STAGE_MIN_WIDTH);
        primaryStage.setMinHeight(STAGE_MIN_HEIGHT);
        primaryStage.show();
        return primaryStage;
    }
    /*
    Set les panneaux de la scène principale de l'application
     */
    private Scene scene(BaseMapController bmc, AircraftController ac,
                        AircraftTableController atc, StatusLineController slc){
        StackPane aeronefPane = new StackPane(bmc.pane(), ac.pane());
        BorderPane tablePane = new BorderPane(atc.pane(),slc.pane(),null,null,null);
        SplitPane mainPane = new SplitPane(aeronefPane, tablePane);
        mainPane.setOrientation(Orientation.VERTICAL);
        return new Scene(mainPane);
    }
    /*
    Lis les messages à partir d'un démodulateur
     */
    private Supplier<Message> readFromStandardInput(AdsbDemodulator demodulator){
        return () -> {
            try {
                RawMessage nextMessage = demodulator.nextMessage();
                if (nextMessage != null) {
                    return MessageParser.parse(nextMessage);
                }
            }
            catch (EOFException ignored){}
            catch (IOException e) {throw new UncheckedIOException(e);}
            return null;
        };
    }
    /*
    Lis les messages à partir d'un fichier
     */
    private Supplier<Message> readFromFiles(List<Message> messages,long bootTime, String fileName){
        readAllMessages(fileName, messages);
        Iterator<Message> it = messages.iterator();
        return () -> {
            if(it.hasNext()) {
                Message message = it.next();
                if (message.timeStampNs() - (System.nanoTime() - bootTime )> 0) {
                    try {
                        Thread.sleep((long)
                                ((message.timeStampNs() - (System.nanoTime() - bootTime)) * TO_MILLI));
                    } catch (InterruptedException ignored) {
                        throw new Error();
                    }
                }
                return message;
            }
            return null;
        };
    }
    /*
    Ajoute les messages à la liste des messages
     */
    private void readAllMessages(String fileName, List<Message> l){
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(
                        new FileInputStream(fileName)))) {
            byte[] bytes = new byte[RawMessage.LENGTH];
            long timeStampNs;
            while (true) {
                timeStampNs = in.readLong();
                int bytesRead = in.readNBytes(bytes, OFFSET, bytes.length);
                assert bytesRead == RawMessage.LENGTH;
                RawMessage message = new RawMessage(timeStampNs, new ByteString(bytes));
                Message m = MessageParser.parse(message);
                if (m != null)
                    l.add(m);
            }
        } catch (EOFException ignored) {}
        catch (IOException e) {throw new UncheckedIOException(e);}
    }

    /*
    Met à jour les états des aéronefs
     */
    private AnimationTimer animationTimer(Queue<Message> queue, AircraftStateManager asm, StatusLineController slc) {
        return new AnimationTimer() {
            long purgeTime;
            @Override
            public void handle(long now) {
                if (now - purgeTime > TO_NANO) {
                    asm.purge();
                    purgeTime = now;
                }
                try {
                    while (!queue.isEmpty()){
                        Message m = queue.poll();
                        asm.updateWithMessage(m);
                        slc.messageCountProperty().set(slc.messageCountProperty().get() + 1);
            }
        } catch (IOException e) {throw new UncheckedIOException(e);}
            }};

    }
}


