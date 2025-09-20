package hr.java.salesforecast.controller.admin;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.repository.ProductRepository;
import hr.java.salesforecast.utilis.ScreenChangerUtilis;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Kontroler koji predstavlja ekran za pretragu svih proizvoda.
 */

public class ProductSearchController {
    private static final Logger log = LoggerFactory.getLogger(ProductSearchController.class);
    @FXML
    public TextField nameTextField;
    @FXML
    public TextField salePriceFromTextField;
    @FXML
    public TextField productionCostFromTextField;
    @FXML
    public TableView<Product> productTableView;
    @FXML
    public TableColumn<Product, String> nameTableColumn;
    @FXML
    public TableColumn<Product, String> salePriceTableColumn;
    @FXML
    public TableColumn<Product, String> productionCostTableColumn;
    @FXML
    public TableColumn<Product, String> idTableColumn;
    @FXML
    public TextField salePriceToTextField;
    @FXML
    public TextField productionCostToTextField;

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {

        idTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getId())));
        nameTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getProductName()));
        salePriceTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getSalePrice())));
        productionCostTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getProductionCost())));

        productTableView.setRowFactory(_ -> {
            TableRow<Product> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty()) ) {
                    Product product = row.getItem();
                    try {
                        showEditScreen(product, event);
                    } catch (LoadingFXMLFileException e) {
                        log.error(e.getMessage(), e);
                    }
                }
            });
            return row ;
        });

    }

    ProductRepository<Product> productRepository = new ProductRepository<>();

    /**
     * Filtriramo podatke koji će se prikazati u tablici prema odabranim vrijdnostima proizvode.
     */

    public void filterProducts() {
        List<Product> productList = productRepository.extractAllObjectsFromDatabase();

        String productName = nameTextField.getText();
        if (!productName.isEmpty()) {
            productList = productList.stream().filter(product -> product.getProductName().
                    toLowerCase().contains(productName.trim().toLowerCase())).toList();
        }

        String salePriceToString = salePriceToTextField.getText();
        if (!salePriceToString.isEmpty()) {
            BigDecimal salePriceTo = new BigDecimal(salePriceToString);
            productList = productList.stream().filter(product -> product.getSalePrice().
                    compareTo(salePriceTo) < 0 ).toList();
        }

        String salePriceFromString = salePriceFromTextField.getText();
        if (!salePriceFromString.isEmpty()) {
            BigDecimal salePriceFrom = new BigDecimal(salePriceFromString);
            productList = productList.stream().filter(product -> product.getSalePrice().
                    compareTo(salePriceFrom) > 0 ).toList();
        }

        String productionCostFromString = productionCostFromTextField.getText();
        if (!productionCostFromString.isEmpty()) {
            BigDecimal productionCostFrom = new BigDecimal(productionCostFromString);
            productList = productList.stream().filter(product -> product.getProductionCost().
                    compareTo(productionCostFrom) > 0).toList();
        }

        String productionCostToString = productionCostToTextField.getText();
        if (!productionCostToString.isEmpty()) {
            BigDecimal productionCostFrom = new BigDecimal(productionCostToString);
            productList = productList.stream().filter(product -> product.getProductionCost().
                    compareTo(productionCostFrom) < 0).toList();
        }

        ObservableList<Product> productObservableList = FXCollections.observableArrayList(productList);
        productTableView.setItems(productObservableList);
    }

    /**
     * Mijenja trenutni ekran s onim za mijenjanje podataka o tvrtki.
     * @param product Tvrtka kojoj želimo mijenjati podatke
     * @param event Događaj koji se dogodi prilikom pritiska miša, pomoću njega se dobiva stage i mijenja scena.
     * @throws LoadingFXMLFileException Baca iznimku ako se dogodi određena pogreška kod fxml datoteke.
     */

    public void showEditScreen(Product product, MouseEvent event) throws LoadingFXMLFileException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/hr/java/salesforecast/screens/adminView/productsEditScreen.fxml"));
            Scene scene = new Scene(loader.load());

            ProductEditController productEditController = loader.getController();
            productEditController.setData(product);

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            stage.setTitle("Edit Product");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            throw new LoadingFXMLFileException(MessagesEnum.FXML_LOAD_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Mijenja trenutni ekran na ekran za dodavanje novog proizvoda.
     * @param event Događaj koji se dogodi prilikom pritiska miša, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showAddNewProductScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/adminView/productsAddScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }
}
