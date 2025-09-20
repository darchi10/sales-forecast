package hr.java.salesforecast.repository;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.EmptyRepositoryResultException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repozitorij s raznim metodama za upravljanje objektima <Code>Product</Code> u bazi podataka.
 * @param <T> Tip podataka mora nasljeđivati klasu <Code>Product</Code>.
 */

public class ProductRepository<T extends Product> implements DatabaseRepositoryMethods<T> {
    private static final Logger log = LoggerFactory.getLogger(ProductRepository.class);

    Database database = new Database();

    @Override
    public T findById(Long id) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT ID, NAME, SALE_PRICE, PRODUCTION_COST FROM PRODUCT WHERE ID = ?");
            stmt.setLong(1, id);

            ResultSet resultSet = stmt.executeQuery();

            if (resultSet.next()) {
                Product product = extractProductFromDatabase(resultSet);
                stmt.close();
                return (T) product;
            }
            else {
                stmt.close();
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
        List<T> allProducts = new ArrayList<>();

        try(Connection connnection = database.connectToDatabase()) {

            Statement statement = connnection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT ID, NAME, SALE_PRICE, PRODUCTION_COST FROM PRODUCT");

            while (resultSet.next()) {
                Product product = extractProductFromDatabase(resultSet);
                allProducts.add((T) product);
            }

            statement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }

        return allProducts;
    }

    /**
     * Izvlači podatke o proizvodu iz rezultata upita baze podataka(<Code>ResultSet</Code>).
     * @param resultSet Set rezultata koji su dobiveni upitom baze podataka.
     * @return Vraća se proizvod stvoren na temelju dobivenih podataka.
     * @throws SQLException Ako dođe do greške prilikom izvršavanja SQL upita ili pristupa podacima iz baze.
     */

    public Product extractProductFromDatabase(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        String name = resultSet.getString("name");
        BigDecimal salePrice = resultSet.getBigDecimal("sale_price");
        BigDecimal productionCost = resultSet.getBigDecimal("production_cost");

        return new Product(id, name, salePrice, productionCost);
    }

    @Override
    public void saveObjectToDatabase(T product) {

        try(Connection connection = database.connectToDatabase()) {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO PRODUCT(NAME, SALE_PRICE, PRODUCTION_COST) VALUES (?, ?, ?)");

            preparedStatement.setString(1, product.getProductName());
            preparedStatement.setBigDecimal(2, product.getSalePrice());
            preparedStatement.setBigDecimal(3, product.getProductionCost());
            preparedStatement.executeUpdate();
            preparedStatement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Mijenja trenutne podatke o proizvodu u bazi podataka.
     * @param product Proizvod kojemu se dogodila promjena podataka.
     */

    public void updateInDatabase(T product) {
        try(Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt1 = connection.prepareStatement(
                    "UPDATE PRODUCT SET NAME = ?, SALE_PRICE = ?, PRODUCTION_COST = ? WHERE ID = ?");

            stmt1.setString(1, product.getProductName());
            stmt1.setBigDecimal(2, product.getSalePrice());
            stmt1.setBigDecimal(3, product.getProductionCost());
            stmt1.setLong(4, product.getId());
            stmt1.executeUpdate();

            if (product instanceof ClothingProduct clothingProduct) {
                PreparedStatement stmt2 = connection.prepareStatement(
                        "DELETE FROM CLOTHING_PRODUCT WHERE PRODUCT_ID = ?");
                PreparedStatement stmt3 = connection.prepareStatement(
                        "INSERT INTO CLOTHING_PRODUCT (PRODUCT_ID, COLOR, SIZE) VALUES (?, ?, ?)");

                stmt2.setLong(1, product.getId());
                stmt2.executeUpdate();
                stmt3.setLong(1, product.getId());
                stmt3.setString(2, clothingProduct.getColor());
                stmt3.setString(3, clothingProduct.getSize());
                stmt3.executeUpdate();

                stmt3.close();
                stmt2.close();
            }
            else if (product instanceof ElectronicProduct electronicProduct) {
                PreparedStatement stmt2 = connection.prepareStatement(
                        "DELETE FROM ELECTRONIC_PRODUCT WHERE PRODUCT_ID = ?");
                PreparedStatement stmt3 = connection.prepareStatement(
                        "INSERT INTO ELECTRONIC_PRODUCT (PRODUCT_ID, WARRANTY_MONTHS, POWER_USAGE) VALUES (?, ?, ?)");

                stmt2.setLong(1, product.getId());
                stmt2.executeUpdate();

                stmt3.setLong(1, product.getId());
                stmt3.setInt(2, electronicProduct.getWarrantyMonths());
                stmt3.setBigDecimal(3, electronicProduct.getPowerUsage());
                stmt3.executeUpdate();

                stmt3.close();
                stmt2.close();
            }
            else if (product instanceof FurnitureProduct furnitureProduct) {
                PreparedStatement stmt2 = connection.prepareStatement(
                        "DELETE FROM FURNITURE_PRODUCT WHERE PRODUCT_ID = ?");
                PreparedStatement stmt3 = connection.prepareStatement(
                        "INSERT INTO FURNITURE_PRODUCT (PRODUCT_ID, MATERIAL, WEIGHT) VALUES (?, ?, ?)");

                stmt2.setLong(1, product.getId());
                stmt2.executeUpdate();

                stmt3.setLong(1, product.getId());
                stmt3.setString(2, furnitureProduct.getMaterial());
                stmt3.setBigDecimal(3, furnitureProduct.getWeight());
                stmt3.executeUpdate();

                stmt3.close();
                stmt2.close();
            }
            stmt1.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Briše navedeni proizvod iz baze podataka.
     * @param product Proizvod koji se briše.
     */

    public void removeObjectFromDatabase(T product) {
        try(Connection connection = database.connectToDatabase()) {
            String sql = "";
            if (product instanceof ElectronicProduct) {
                sql = "DELETE FROM ELECTRONIC_PRODUCT WHERE PRODUCT_ID = ?";
            }
            else if (product instanceof FurnitureProduct) {
                sql = "DELETE FROM FURNITURE_PRODUCT WHERE PRODUCT_ID = ?";
            }
            else {
                sql = "DELETE FROM CLOTHING_PRODUCT WHERE PRODUCT_ID = ?";
            }
            PreparedStatement stmt1 = connection.prepareStatement(sql);
            PreparedStatement stmt2 = connection.prepareStatement("DELETE FROM PRODUCT WHERE ID = ?");

            stmt1.setLong(1, product.getId());
            stmt1.executeUpdate();
            stmt2.setLong(1, product.getId());
            stmt2.executeUpdate();

            stmt1.close();
            stmt2.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

}
