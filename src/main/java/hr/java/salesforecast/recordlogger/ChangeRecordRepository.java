package hr.java.salesforecast.recordlogger;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.exception.ThreadWaitingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Upravlja zapisima o promjenama u aplikaciji tako da ih sprema u buffer i svaki određeni period taj buffer
 * s promjenama sprema u datoteku.
 */

public class ChangeRecordRepository {
    private static final Logger log = LoggerFactory.getLogger(ChangeRecordRepository.class);
    private static final String FILE_PATH = "logs/promjene.dat";
    private static boolean fileAccess = false;
    private static final Set<ChangeRecordLogger> pendingChanges = new HashSet<>();

    /**
     * Dodaje promjenu na buffer.
     * @param change Promjena koja se dodaje na buffer.
     */

    public static void addChangeToBuffer(ChangeRecordLogger change) {
        pendingChanges.add(change);
    }

    /**
     * Briše sve podatke iz buffera.
     */

    public static void clearBuffer() {
        pendingChanges.clear();
    }

    /**
     * Služi za dobivanje svih zapisa o promjenama s buffera.
     * @return Vraća sve promjene s buffera.
     */

    public static Set<ChangeRecordLogger> getAllPendingChanges() {
        return new HashSet<>(pendingChanges);
    }

    /**
     * Služi za dobivanje svih zapisa (deserijalizacija) o promjenama s binarne datoteke.
     * @return Vraća sve promjene s datoteke.
     */

    public synchronized Set<ChangeRecordLogger> getAllRecordChanges() {

        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return new HashSet<>();
        }

        while(fileAccess) {
            try {
                wait();
            } catch (InterruptedException e) {
                log.error(MessagesEnum.THREAD_WAIT_EXCEPTION.getMessage());
                Thread.currentThread().interrupt();
                throw new ThreadWaitingException(MessagesEnum.THREAD_WAIT_EXCEPTION.getMessage(), e);
            }
        }

        fileAccess = true;

        try (ObjectInputStream objectInputStream = new ObjectInputStream(new FileInputStream(FILE_PATH))) {
            return (HashSet<ChangeRecordLogger>) objectInputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            log.error(MessagesEnum.FILE_LOAD_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.FILE_LOAD_EXCEPTION.getMessage(), e);
        } finally {
            fileAccess = false;
            notifyAll();
        }
    }

    /**
     * Sprema sve promjene serijalizacijom na binarnu datoteku.
     * @param allChanges Promjene koje se spremaju na datoteku.
     */

    public synchronized void saveAllRecordChanges(Set<ChangeRecordLogger> allChanges) {
        while(fileAccess) {
            try {
                wait();
            } catch (InterruptedException e) {
                log.error(MessagesEnum.THREAD_WAIT_EXCEPTION.getMessage());
                Thread.currentThread().interrupt();
                throw new ThreadWaitingException(MessagesEnum.THREAD_WAIT_EXCEPTION.getMessage(), e);
            }
        }

        fileAccess = true;

        try (ObjectOutputStream objectOutputStream = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            objectOutputStream.writeObject(allChanges);
        } catch (IOException e) {
            log.error(MessagesEnum.FILE_LOAD_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.FILE_LOAD_EXCEPTION.getMessage(), e);
        } finally {
            fileAccess = false;
            notifyAll();
        }
    }
}
