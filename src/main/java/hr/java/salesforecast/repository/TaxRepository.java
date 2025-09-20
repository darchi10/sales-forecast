package hr.java.salesforecast.repository;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.EmptyRepositoryResultException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.Tax;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repozitorij s raznim metodama za upravljanje objektima <Code>Tax</Code> u bazi podataka.
 */

public class TaxRepository {
    private static final Logger log = LoggerFactory.getLogger(TaxRepository.class);

    Database database = new Database();

    /**
     * Pronalazi porez u bazi podataka prema navedenom imenu.
     * @param name Ime koje se traži.
     * @return Vraća se pronađeni objekt iz baze podatak tipa <Code>Tax</Code>.
     */

    public Tax findByName(String name) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT TAX_NAME, TAX_RATE FROM TAX WHERE TAX_NAME = ?");
            stmt.setString(1, name);

            ResultSet resultSet = stmt.executeQuery();

            if (resultSet.next()) {
                Tax tax = extractTaxFromDatabase(resultSet);
                stmt.close();
                return tax;
            }
            else {
                stmt.close();
                String error = "Tax with name: " + name + " not found";
                log.error(error);
                throw new EmptyRepositoryResultException(error);
            }
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Dohvaća sve objekte tipa <Code>Tax</Code> iz baze podataka.
     * @return Vraća se lista svih poreza.
     */

    public List<Tax> extractAllObjectsFromDatabase() {
        List<Tax> taxList = new ArrayList<>();

        try(Connection connnection = database.connectToDatabase()) {

            Statement statement = connnection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT TAX_NAME, TAX_RATE FROM TAX");

            while (resultSet.next()) {
                Tax tax = extractTaxFromDatabase(resultSet);
                taxList.add(tax);
            }

            statement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }

        return taxList;
    }

    /**
     * Izvlači podatke o porezu iz rezultata upita baze podataka(<Code>ResultSet</Code>).
     * @param resultSet Set rezultata koji su dobiveni upitom baze podataka.
     * @return Vraća se porez stvoren na temelju dobivenih podataka.
     * @throws SQLException Ako dođe do greške prilikom izvršavanja SQL upita ili pristupa podacima iz baze.
     */

    public Tax extractTaxFromDatabase(ResultSet resultSet) throws SQLException {
        String taxName = resultSet.getString("TAX_NAME");
        BigDecimal taxRate = resultSet.getBigDecimal("TAX_RATE");
        return new Tax(taxName, taxRate);
    }
}
