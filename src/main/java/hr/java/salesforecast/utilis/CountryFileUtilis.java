package hr.java.salesforecast.utilis;

import hr.java.salesforecast.exception.FileAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Pomoću klase čitamo i vraćamo iz datoteke sve države svijeta koje postoje
 */

public class CountryFileUtilis {
    private static final String COUNTRY_FILE_PATH = "dat/allCountries.txt";
    private static final Logger log = LoggerFactory.getLogger(CountryFileUtilis.class);

    private CountryFileUtilis() {}

    /**
     * Čitamo iz datoteke sve države svijeta
     * @return Vraćamo listu stringova naziva država
     */

    public static List<String> getAllCountries() {
        List<String> countries;

        try(Stream<String> stream = Files.lines(Path.of(COUNTRY_FILE_PATH))) {
            countries = stream.toList();
        }
        catch (IOException e) {
            String error = "Error while trying to access file";
            log.error(error);
            throw new FileAccessException(error, e);
        }

        return countries;
    }
}
