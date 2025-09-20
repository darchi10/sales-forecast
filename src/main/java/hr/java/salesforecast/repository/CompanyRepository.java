package hr.java.salesforecast.repository;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.EmptyRepositoryResultException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.Company;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.model.SaleGoal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repozitorij s raznim metodama za upravljanje objektima <Code>Company</Code> u bazi podataka.
 * @param <T> Tip podataka mora nasljeđivati klasu <Code>Company</Code>.
 */

public class CompanyRepository <T extends Company<Product>> implements DatabaseRepositoryMethods<T>{
    private static final Logger log = LoggerFactory.getLogger(CompanyRepository.class);
    Database database = new Database();
    ProductRepository<Product> productRepository = new ProductRepository<>();

    @Override
    public T findById(Long id) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT ID, NAME, COUNTRY FROM COMPANY WHERE ID = ?");
            stmt.setLong(1, id);

            ResultSet resultSet = stmt.executeQuery();
            Statement statement = connection.createStatement();

            if (resultSet.next()) {
                Company<Product> company = extractCompanyFromDatabase(resultSet, statement);
                stmt.close();
                statement.close();
                return (T) company;
            }
            else {
                stmt.close();
                String error = "Company with id: " + id + " not found";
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
        List<T> allCompanies = new ArrayList<>();

        try(Connection connnection = database.connectToDatabase()) {

            Statement statement = connnection.createStatement();
            Statement statement2 = connnection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT ID, NAME, COUNTRY FROM COMPANY");

            while (resultSet.next()) {
                Company<Product> company = extractCompanyFromDatabase(resultSet, statement2);
                allCompanies.add((T) company);
            }

            statement.close();
            statement2.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }

        return allCompanies;
    }

    /**
     * Izvlači podatke o tvrtki iz rezultata upita baze podataka(<Code>ResultSet</Code>).
     * @param resultSet Set rezultata koji su dobiveni upitom baze podataka.
     * @param statement Korišten za izvršavanje dodatnog upita radi dohvaćanja proizvoda tvrtke.
     * @return Vraća se tvrtka stvorena na temelju dobivenih podataka.
     * @throws SQLException Ako dođe do greške prilikom izvršavanja SQL upita ili pristupa podacima iz baze.
     */

    public Company<Product> extractCompanyFromDatabase(ResultSet resultSet, Statement statement) throws SQLException {
        Long id = resultSet.getLong("id");
        String name = resultSet.getString("name");
        String country = resultSet.getString("country");
        List<Product> products = new ArrayList<>();
        Map<Product, Integer> saleGoals = new HashMap<>();

        ResultSet resultSet2 = statement.executeQuery("SELECT COMPANY_ID, PRODUCT_ID, EXPECTED_SALES" +
                " FROM COMPANY_PRODUCTS");

        while (resultSet2.next()) {
            Long companyId = resultSet2.getLong("company_id");
            Long productId = resultSet2.getLong("product_id");
            Integer expectedSales = resultSet2.getInt("expected_sales");
            if (companyId.equals(id)) {
                Product product = productRepository.findById(productId);
                products.add(product);
                saleGoals.put(product, expectedSales);
            }
        }
        SaleGoal<Product, Integer> saleGoal = new SaleGoal<>(saleGoals);
        resultSet2.close();

        return new Company<>(id, name, country, products, saleGoal);
    }

    @Override
    public void saveObjectToDatabase(T company) {

        try(Connection connection = database.connectToDatabase()) {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO COMPANY(NAME, COUNTRY) VALUES (?, ?)");

            preparedStatement.setString(1, company.getCompanyName());
            preparedStatement.setString(2, company.getCompanyCountry());
            preparedStatement.executeUpdate();

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(
                    "SELECT ID FROM COMPANY WHERE ID=(SELECT max(id) FROM COMPANY);");
            Long companyId = 0L;
            if (resultSet.next()) {
                companyId = resultSet.getLong("id");
            }

            PreparedStatement preparedStatement2 = connection.prepareStatement(
                    "INSERT INTO COMPANY_PRODUCTS(COMPANY_ID, PRODUCT_ID, EXPECTED_SALES) VALUES (?, ?, ?)");
            SaleGoal<Product, Integer> saleGoal = company.getSaleGoal();
            Map<Product, Integer> productSalesMap = saleGoal.getNumberOfExcpectedSalesPerProduct();

            preparedStatement2.setLong(1, companyId);
            for (Map.Entry<Product, Integer> entry : productSalesMap.entrySet()) {
                preparedStatement2.setLong(2, entry.getKey().getId());
                preparedStatement2.setInt(3, entry.getValue());
                preparedStatement2.addBatch();
            }

            preparedStatement2.executeBatch();

            statement.close();
            preparedStatement2.close();
            preparedStatement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Mijenja trenutne podatke o tvrtki u bazi podataka.
     * @param company Tvrtka kojoj se dogodila promjena podataka.
     */

    public void updateInDatabase(T company) {
        try(Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt1 = connection.prepareStatement(
                    "UPDATE COMPANY SET NAME = ?, COUNTRY = ? WHERE ID = ?");
            PreparedStatement stmt2 = connection.prepareStatement(
                    "DELETE FROM COMPANY_PRODUCTS WHERE COMPANY_ID = ?");
            PreparedStatement stmt3 = connection.prepareStatement(
                    "INSERT INTO COMPANY_PRODUCTS (COMPANY_ID, PRODUCT_ID, EXPECTED_SALES) VALUES (?, ?, ?)");

            stmt1.setString(1, company.getCompanyName());
            stmt1.setString(2, company.getCompanyCountry());
            stmt1.setLong(3, company.getId());
            stmt1.executeUpdate();

            stmt2.setLong(1, company.getId());
            stmt2.executeUpdate();

            SaleGoal<Product, Integer> saleGoal = company.getSaleGoal();
            Map<Product, Integer> productSalesMap = saleGoal.getNumberOfExcpectedSalesPerProduct();

            stmt3.setLong(1, company.getId());
            for (Map.Entry<Product, Integer> entry : productSalesMap.entrySet()) {
                stmt3.setLong(2, entry.getKey().getId());
                stmt3.setInt(3, entry.getValue());
                stmt3.addBatch();
            }

            stmt3.executeBatch();

            stmt1.close();
            stmt2.close();
            stmt3.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Briše navedenu tvrtku iz baze podataka.
     * @param company Tvrtka koja se briše.
     */

    public void removeObjectFromDatabase(T company) {
        try(Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt1 = connection.prepareStatement("DELETE FROM COMPANY_PRODUCTS WHERE COMPANY_ID = ?");
            PreparedStatement stmt2 = connection.prepareStatement("DELETE FROM COMPANY WHERE ID = ?");

            stmt1.setLong(1, company.getId());
            stmt1.executeUpdate();
            stmt2.setLong(1, company.getId());
            stmt2.executeUpdate();

            stmt1.close();
            stmt2.close();
    } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }
}
