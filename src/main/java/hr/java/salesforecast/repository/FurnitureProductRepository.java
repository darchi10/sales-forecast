package hr.java.salesforecast.repository;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.EmptyRepositoryResultException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.FurnitureProduct;
import hr.java.salesforecast.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repozitorij s raznim metodama za upravljanje objektima <Code>FurnitureProduct</Code>-a u bazi podataka.
 * @param <T> Tip podataka mora nasljeđivati klasu <Code>FurnitureProduct</Code>.
 */

public class FurnitureProductRepository <T extends FurnitureProduct> implements DatabaseRepositoryMethods<T> {

    private static final Logger log = LoggerFactory.getLogger(FurnitureProductRepository.class);
    Database database = new Database();
    ProductRepository<Product> productRepository = new ProductRepository<>();

    @Override
    public T findById(Long id) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT ID, PRODUCT_ID, MATERIAL, WEIGHT FROM FURNITURE_PRODUCT WHERE ID = ?");
            stmt.setLong(1, id);

            ResultSet resultSet = stmt.executeQuery();
            stmt.close();
            if (resultSet.next()) {
                return (T) extractFurnitureProductFromDatabase(resultSet);
            }
            else {
                String error = "Product with id " + id + " not found";
                log.error(error);
                throw new EmptyRepositoryResultException(error);
            }
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);        }
    }

    @Override
    public List<T> extractAllObjectsFromDatabase() {
        List<T> furnitureProducts = new ArrayList<>();
        try(Connection connection = database.connectToDatabase()) {

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT PRODUCT_ID, MATERIAL, WEIGHT" +
                    " FROM FURNITURE_PRODUCT");

            while(resultSet.next()) {
                FurnitureProduct furnitureProduct = extractFurnitureProductFromDatabase(resultSet);
                furnitureProducts.add((T) furnitureProduct);
            }
            statement.close();

        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }

        return furnitureProducts;
    }

    /**
     * Izvlači podatke o namještajnim proizvodima iz rezultata upita baze podataka(<Code>ResultSet</Code>).
     * @param resultSet Set rezultata koji su dobiveni upitom baze podataka.
     * @return Vraća se namještajni proizvod stvoren na temelju dobivenih podataka.
     * @throws SQLException Baca se ako dođe do pogreške kod dobivanja podataka iz <Code>ResultSet</Code>-a.
     */

    private FurnitureProduct extractFurnitureProductFromDatabase(ResultSet resultSet) throws SQLException {
        Long productId = resultSet.getLong("PRODUCT_ID");
        String material = resultSet.getString("MATERIAL");
        BigDecimal weight = resultSet.getBigDecimal("WEIGHT");

        Product product = productRepository.findById(productId);
        return new FurnitureProduct(product, material, weight);
    }

    @Override
    public void saveObjectToDatabase(T furnitureProduct) {

        try(Connection connection = database.connectToDatabase()) {
            Product product = new Product(furnitureProduct.getProductName(), furnitureProduct.getSalePrice(),
                    furnitureProduct.getProductionCost());

            productRepository.saveObjectToDatabase(product);

            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO FURNITURE_PRODUCT(PRODUCT_ID, MATERIAL, WEIGHT) VALUES (?, ?, ?)");

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(
                    "SELECT ID FROM PRODUCT WHERE ID=(SELECT max(id) FROM PRODUCT);");

            if (resultSet.next()) {
                preparedStatement.setLong(1, resultSet.getLong("id"));
                preparedStatement.setString(2, furnitureProduct.getMaterial());
                preparedStatement.setBigDecimal(3, furnitureProduct.getWeight());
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
