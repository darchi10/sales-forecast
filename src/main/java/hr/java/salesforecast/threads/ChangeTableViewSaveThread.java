package hr.java.salesforecast.threads;

import hr.java.salesforecast.recordlogger.ChangeRecordLogger;
import hr.java.salesforecast.recordlogger.ChangeRecordRepository;

import java.util.Set;

/**
 * Predstavlja nit koja se koristi tako da sprema podatke o promjenama na binarnu datoteku.
 */

public class ChangeTableViewSaveThread implements Runnable {

    ChangeRecordRepository changeRecordRepository = new ChangeRecordRepository();

    /**
     * Kod koji nit izvodi nakon što uđe u stanje Runnable
     */

    @Override
    public void run() {
        Set<ChangeRecordLogger> allChanges = changeRecordRepository.getAllRecordChanges();

        allChanges.addAll(ChangeRecordRepository.getAllPendingChanges());

        changeRecordRepository.saveAllRecordChanges(allChanges);

        ChangeRecordRepository.clearBuffer();

    }
}
