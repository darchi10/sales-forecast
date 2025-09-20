package hr.java.salesforecast.enums;

/**
 * Sadržava poruke koje se ispisivaju kada se dogodi neka iznimka
 */

public enum MessagesEnum {

    FXML_LOAD_EXCEPTION ("Error while trying to load FXML file"),
    PROPERTIES_FILE_LOAD_EXCEPTION ("An error occurred while trying to load properties file!"),
    FILE_LOAD_EXCEPTION("An error occurred while trying to load file!"),
    THREAD_WAIT_EXCEPTION("Thread error while waiting for fileAccess"),
    THREAD_SLEEP_EXCEPTION("Thread error while sleeping"),
    DATABASE_ACCESS_EXCEPTION("Error occurred while accessing the database"),
    FILE_NOT_FOUND_EXCEPTION("File not found");


    private String message;

    MessagesEnum(String s) {
        message = s;
    }

    public String getMessage() {
        return message;
    }
}
