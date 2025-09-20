package hr.java.salesforecast.threads;

import hr.java.salesforecast.recordlogger.ChangeRecordLogger;
import hr.java.salesforecast.recordlogger.ChangeRecordRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableView;

import java.util.*;

/**
 * Predstavlja nit koja se koristi tako da čita podatke o promjenama iz binarne datoteke te ih prikazuje
 * na <Code>TableView</Code>-u.
 */

public class ChangeTableViewUpdaterThread implements Runnable{
    private TableView<ChangeRecordLogger> changeTableView;

    public ChangeTableViewUpdaterThread(TableView<ChangeRecordLogger> changeTableView) {
        this.changeTableView = changeTableView;
    }

    ChangeRecordRepository changeRecordRepository = new ChangeRecordRepository();

    /**
     * Kod koji nit izvodi nakon što uđe u stanje Runnable
     */

    @Override
    public void run() {
        Set<ChangeRecordLogger> allChanges = changeRecordRepository.getAllRecordChanges();

        SortedSet<ChangeRecordLogger> allChangesSorted = new TreeSet<>(
                Comparator.comparing(ChangeRecordLogger::getTimeOfChange));

        allChangesSorted.addAll(allChanges);

        ObservableList<ChangeRecordLogger> changeRecordLoggers = FXCollections.observableArrayList(allChangesSorted);

        Platform.runLater(() -> changeTableView.setItems(changeRecordLoggers));

    }

}
