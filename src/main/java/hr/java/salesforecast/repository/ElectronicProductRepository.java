package hr.java.salesforecast.repository;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.EmptyRepositoryResultException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.ElectronicProduct;
import hr.java.salesforecast.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repozitorij s raznim metodama za upravljanje objektima <Code>ElectronicProduct</Code>-a u bazi podataka.
 * @param <T> Tip podataka mora nasljeđivati klasu <Code>ElectronicProduct</Code>.
 */

public class ElectronicProductRepository <T extends ElectronicProduct> implements DatabaseRepositoryMethods<T>{
    private static final Logger log = LoggerFactory.getLogger(ElectronicProductRepository.class);

    Database database = new Database();
    ProductRepository<Product> productRepository = new ProductRepository<>();

    @Override
    public T findById(Long id) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT ID, PRODUCT_ID, WARRANTY_MONTHS, POWER_USAGE FROM ELECTRONIC_PRODUCT WHERE ID = ?");
            stmt.setLong(1, id);

            ResultSet resultSet = stmt.executeQuery();
            stmt.close();
            if (resultSet.next()) {
                return (T) extractElectronicProductFromDatabase(resultSet);
            }
            else {
                String error = "Product with id " + id + " not found";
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
        List<T> electronicProducts = new ArrayList<>();
        try(Connection connection = database.connectToDatabase()) {

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT PRODUCT_ID, WARRANTY_MONTHS, POWER_USAGE" +
                    " FROM ELECTRONIC_PRODUCT");

            while(resultSet.next()) {
                ElectronicProduct electronicProduct = extractElectronicProductFromDatabase(resultSet);
                electronicProducts.add((T) electronicProduct);
            }
            statement.close();

        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }

        return electronicProducts;
    }

    /**
     * Izvlači podatke o električnim proizvodima iz rezultata upita baze podataka(<Code>ResultSet</Code>).
     * @param resultSet Set rezultata koji su dobiveni upitom baze podataka.
     * @return Vraća se električni proizvod stvoren na temelju dobivenih podataka.
     * @throws SQLException Baca se ako dođe do pogreške kod dobivanja podataka iz <Code>ResultSet</Code>-a.
     */

    private ElectronicProduct extractElectronicProductFromDatabase(ResultSet resultSet) throws SQLException {
        Long productId = resultSet.getLong("PRODUCT_ID");
        Integer warrantyMonths = resultSet.getInt("WARRANTY_MONTHS");
        BigDecimal powerUsage = resultSet.getBigDecimal("POWER_USAGE");

        Product product = productRepository.findById(productId);
        return new ElectronicProduct(product, warrantyMonths, powerUsage);
    }

    @Override
    public void saveObjectToDatabase(T electronicProduct) {

        try(Connection connection = database.connectToDatabase()) {
            Product product = new Product(electronicProduct.getProductName(), electronicProduct.getSalePrice(),
                    electronicProduct.getProductionCost());

            productRepository.saveObjectToDatabase(product);

            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO ELECTRONIC_PRODUCT(PRODUCT_ID, WARRANTY_MONTHS, POWER_USAGE) VALUES (?, ?, ?)");

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(
                    "SELECT ID FROM PRODUCT WHERE ID=(SELECT max(id) FROM PRODUCT);");

            if (resultSet.next()) {
                preparedStatement.setLong(1, resultSet.getLong("id"));
                preparedStatement.setInt(2, electronicProduct.getWarrantyMonths());
                preparedStatement.setBigDecimal(3, electronicProduct.getPowerUsage());
                preparedStatement.executeUpdate();
            }
            statement.close();
            preparedStatement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

}
