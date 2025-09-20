package hr.java.salesforecast.repository;

import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Omogućava povezivanje i prekid veze s bazom podataka
 */

public class Database {

    /**
     * Povezuje se s bazom podataka koristeći podatke iz "database.properties" datoteke.
     * @return Vraća se <Code>Connection</Code> objekt.
     * @throws IOException Baca se ukoliko dođe do greške čitanja datoteke.
     * @throws SQLException Baca se ukoliko dođe do greške kod povezivanja na bazu podataka.
     */

    public Connection connectToDatabase() throws IOException, SQLException {

        Properties props = new Properties();
        try(FileReader fileReader = new FileReader("database.properties")) {
            props.load(fileReader);
        }
        return DriverManager.getConnection(
                props.getProperty("databaseURL"),
                props.getProperty("username"),
                props.getProperty("password"));

    }

    /**
     * Prekida se veza s bazom podataka.
     * @param connection Veza koja se prekida.
     * @throws SQLException Baca se ukoliko dođe do greške kod zatvaranja veze s bazom podataka.
     */

    public void disconnectFromDatabase(Connection connection) throws SQLException {
        connection.close();
    }

}
