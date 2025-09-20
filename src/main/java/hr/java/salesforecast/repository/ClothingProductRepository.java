package hr.java.salesforecast.repository;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.EmptyRepositoryResultException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.ClothingProduct;
import hr.java.salesforecast.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repozitorij s raznim metodama za upravljanje objektima <Code>ClothingProduct</Code>-a u bazi podataka.
 * @param <T> Tip podataka mora nasljeđivati klasu <Code>ClothingProduct</Code>.
 */

public class ClothingProductRepository <T extends ClothingProduct> implements DatabaseRepositoryMethods<T> {
    private static final Logger log = LoggerFactory.getLogger(ClothingProductRepository.class);
    Database database = new Database();
    ProductRepository<Product> productRepository = new ProductRepository<>();

    @Override
    public T findById(Long id) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT ID, PRODUCT_ID, COLOR, SIZE FROM CLOTHING_PRODUCT WHERE ID = ?");
            stmt.setLong(1, id);

            ResultSet resultSet = stmt.executeQuery();
            stmt.close();
            if (resultSet.next()) {
                return (T) extractClothingProductFromDatabase(resultSet);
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
        List<T> clothingProducts = new ArrayList<>();
        try(Connection connection = database.connectToDatabase()) {

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT PRODUCT_ID, COLOR, SIZE" +
                    " FROM CLOTHING_PRODUCT");

            while(resultSet.next()) {
                ClothingProduct clothingProduct = extractClothingProductFromDatabase(resultSet);
                clothingProducts.add((T) clothingProduct);
            }
            statement.close();

        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }

        return clothingProducts;
    }

    /**
     * Izvlači podatke o odjevnim proizvodima iz rezultata upita baze podataka(<Code>ResultSet</Code>).
     * @param resultSet Set rezultata koji su dobiveni upitom baze podataka.
     * @return Vraća se odjevni proizvod stvoren na temelju dobivenih podataka.
     * @throws SQLException Baca se ako dođe do pogreške kod dobivanja podataka iz <Code>ResultSet</Code>-a.
     */

    private ClothingProduct extractClothingProductFromDatabase(ResultSet resultSet) throws SQLException {
        Long productId = resultSet.getLong("PRODUCT_ID");
        String color = resultSet.getString("COLOR");
        String size = resultSet.getString("SIZE");

        Product product = productRepository.findById(productId);
        return new ClothingProduct(product, color, size);
    }

    @Override
    public void saveObjectToDatabase(T clothingProduct) {

        try(Connection connection = database.connectToDatabase()) {
            Product product = new Product(clothingProduct.getProductName(), clothingProduct.getSalePrice(),
                    clothingProduct.getProductionCost());

            productRepository.saveObjectToDatabase(product);

            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO CLOTHING_PRODUCT(PRODUCT_ID, COLOR, SIZE) VALUES (?, ?, ?)");

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(
                    "SELECT ID FROM PRODUCT WHERE ID=(SELECT max(id) FROM PRODUCT);");

            if (resultSet.next()) {
                preparedStatement.setLong(1, resultSet.getLong("id"));
                preparedStatement.setString(2, clothingProduct.getColor());
                preparedStatement.setString(3, clothingProduct.getSize());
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
