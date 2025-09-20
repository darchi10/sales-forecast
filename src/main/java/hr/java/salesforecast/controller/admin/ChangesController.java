package hr.java.salesforecast.controller.admin;

import hr.java.salesforecast.recordlogger.ChangeRecordLogger;
import hr.java.salesforecast.threads.ChangeTableViewUpdaterThread;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Duration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Kontroler za promjene u kojemu se nalazi tablica sa svim podatcima o prodajama
 */

public class ChangesController {
    @FXML
    public TableView<ChangeRecordLogger> changesTableView;
    @FXML
    public TableColumn<ChangeRecordLogger, String> objectTableColumn;
    @FXML
    public TableColumn<ChangeRecordLogger, String> fieldTableColumn;
    @FXML
    public TableColumn<ChangeRecordLogger, String> oldValueTableColumn;
    @FXML
    public TableColumn<ChangeRecordLogger, String> newValueTableColumn;
    @FXML
    public TableColumn<ChangeRecordLogger, String> roleTableColumn;
    @FXML
    public TableColumn<ChangeRecordLogger, String> timeTableColumn;

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo tablicu.
     */

    public void initialize() {
        objectTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getObjectChanged()));
        fieldTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFieldChanged()));
        oldValueTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getOldValue()));
        newValueTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNewValue()));
        roleTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getAccountType().name()));
        timeTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getTimeOfChange())));

        Timeline refreshTableViewTimeLine = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            ExecutorService executor = Executors.newFixedThreadPool(1);
            executor.execute(new ChangeTableViewUpdaterThread(changesTableView));
            executor.shutdown();
        }
        ),
                new KeyFrame(Duration.seconds(10))
        );
        refreshTableViewTimeLine.setCycleCount(Animation.INDEFINITE);
        refreshTableViewTimeLine.play();
    }
}
