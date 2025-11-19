package ch.epfl.javions.gui;
/*
 *  Author:     Mate
 *  Date:
 */

import javafx.beans.property.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;

public final class StatusLineController {
    public final static String LINE_STYLE_SHEET = "status.css";
    public final static String VISIBLE_AERONEF = "Aéronefs visibles : %s";
    public final static String MESSAGE_RECEIVED = "Messages reçus : %s";
    private Pane statusLine;
    private final IntegerProperty aircraftCountProperty;
    private final LongProperty messageCountProperty;

    public StatusLineController() {
        this.aircraftCountProperty = new SimpleIntegerProperty();
        this.messageCountProperty = new SimpleLongProperty();
        setPane();

    }
    public Pane pane(){
        return statusLine;
    }
    public IntegerProperty aircraftCountProperty(){
        return aircraftCountProperty;
    }
    public LongProperty messageCountProperty(){
        return messageCountProperty;
    }
    private void setPane(){
        Text aircraftCount = new Text();
        aircraftCount.textProperty().bind(aircraftCountProperty.asString(VISIBLE_AERONEF));
        Text messageCount = new Text();
        messageCount.textProperty().bind(messageCountProperty.asString(MESSAGE_RECEIVED));
        statusLine = new BorderPane(null, null, messageCount, null, aircraftCount);
        statusLine.getStylesheets().add(LINE_STYLE_SHEET);
    }
}
