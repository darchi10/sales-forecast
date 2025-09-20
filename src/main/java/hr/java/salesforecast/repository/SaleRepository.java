package hr.java.salesforecast.repository;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.EmptyRepositoryResultException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.Company;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.model.Sale;
import hr.java.salesforecast.model.Tax;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repozitorij s raznim metodama za upravljanje objektima <Code>Sale</Code> u bazi podataka.
 * @param <T> Tip podataka mora nasljeđivati klasu <Code>Sale</Code>.
 */

public class SaleRepository<T extends Sale> implements DatabaseRepositoryMethods<T>{
    private static final Logger log = LoggerFactory.getLogger(SaleRepository.class);

    Database database = new Database();
    CompanyRepository<Company<Product>> companyRepository = new CompanyRepository<>();
    TaxRepository taxRepository = new TaxRepository();
    ProductRepository<Product> productRepository = new ProductRepository<>();

    @Override
    public T findById(Long id) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT ID, PRODUCT_ID, QUANTITY, COMPANY_ID, TAX_NAME, DATE_OF_SALE FROM SALE WHERE ID = ?");
            stmt.setLong(1, id);

            ResultSet resultSet = stmt.executeQuery();

            if (resultSet.next()) {
                Sale sale = extractSaleFromDatabase(resultSet);
                stmt.close();
                return (T) sale;
            }
            else {
                stmt.close();
                String error = "Sale with id: " + id + " not found";
                log.error(error);
                throw new EmptyRepositoryResultException(error);
            }
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    @Override
    public List<T> extractAllObjectsFromDatabase() {
        List<T> allSales = new ArrayList<>();

        try(Connection connnection = database.connectToDatabase()) {

            Statement statement = connnection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT ID, PRODUCT_ID, QUANTITY, COMPANY_ID, TAX_NAME," +
                    " DATE_OF_SALE FROM SALE");

            while (resultSet.next()) {
                Sale sale = extractSaleFromDatabase(resultSet);
                allSales.add((T) sale);
            }

            statement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
        return allSales;
    }

    /**
     * Izvlači podatke o prodaji iz rezultata upita baze podataka(<Code>ResultSet</Code>).
     * @param resultSet Set rezultata koji su dobiveni upitom baze podataka.
     * @return Vraća se prodaja stvorena na temelju dobivenih podataka.
     * @throws SQLException Ako dođe do greške prilikom izvršavanja SQL upita ili pristupa podacima iz baze.
     */

    public Sale extractSaleFromDatabase(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        Long productId = resultSet.getLong("product_id");
        Product product = productRepository.findById(productId);
        Integer quantity = resultSet.getInt("quantity");
        Long companyId = resultSet.getLong("company_id");
        Company<Product> company = companyRepository.findById(companyId);
        String taxName = resultSet.getString("tax_name");
        Tax tax = taxRepository.findByName(taxName);
        LocalDate date = resultSet.getDate("date_of_sale").toLocalDate();

        return new Sale.Builder().withId(id).withProduct(product).withQuantity(quantity).
                withCompany(company).withTax(tax).withDateOfSale(date).build();
    }

    @Override
    public void saveObjectToDatabase(T entity) {
        try(Connection connection = database.connectToDatabase()) {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO SALE(PRODUCT_ID, QUANTITY, COMPANY_ID, TAX_NAME, DATE_OF_SALE) VALUES (?, ?, ?, ?, ?)");

            preparedStatement.setLong(1, entity.getProduct().getId());
            preparedStatement.setInt(2, entity.getQuantity());
            preparedStatement.setLong(3, entity.getCompany().getId());
            preparedStatement.setString(4, entity.getTax().name());
            preparedStatement.setDate(5, Date.valueOf(entity.getDateOfSale()));
            preparedStatement.executeUpdate();
            preparedStatement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Mijenja trenutne podatke o prodaji u bazi podataka.
     * @param sale Prodaja kojoj se dogodila promjena podataka.
     */

    public void updateInDatabase(T sale) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt1 = connection.prepareStatement(
                    "UPDATE SALE SET PRODUCT_ID = ?, QUANTITY = ?, COMPANY_ID = ?, DATE_OF_SALE = ?, TAX_NAME = ? WHERE ID = ?");

            stmt1.setLong(1, sale.getProduct().getId());
            stmt1.setInt(2, sale.getQuantity());
            stmt1.setLong(3, sale.getCompany().getId());
            stmt1.setDate(4, Date.valueOf(sale.getDateOfSale()));
            stmt1.setString(5, sale.getTax().name());
            stmt1.setLong(6, sale.getId());
            stmt1.executeUpdate();

            stmt1.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Briše navedenu prodaju iz baze podataka.
     * @param sale Prodaja koja se briše.
     */

    public void removeObjectFromDatabase(T sale) {
        try(Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt1 = connection.prepareStatement(
                    "DELETE FROM SALE WHERE ID = ?");

            stmt1.setLong(1, sale.getId());
            stmt1.executeUpdate();

            stmt1.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }
}
