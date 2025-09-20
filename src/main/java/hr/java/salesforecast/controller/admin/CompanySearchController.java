package hr.java.salesforecast.controller.admin;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.model.Company;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.repository.CompanyRepository;
import hr.java.salesforecast.repository.ProductRepository;
import hr.java.salesforecast.utilis.CountryFileUtilis;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Kontroler ekrana koji prikazuje tablicu svih postojećih kompanija
 */

public class CompanySearchController {
    private static final Logger log = LoggerFactory.getLogger(CompanySearchController.class);
    @FXML
    public TableView<Company<Product>> companyTableView;
    @FXML
    public TableColumn<Company<Product>, String> nameTableColumn;
    @FXML
    public TableColumn<Company<Product>, String> countryTableColumn;
    @FXML
    public TableColumn<Company<Product>, String> productTableColumn;
    @FXML
    public TableColumn<Company<Product>, String> saleGoalTableColumn;
    @FXML
    public TableColumn<Company<Product>, String> idTableColumn;
    @FXML
    public TextField nameTextField;
    @FXML
    public ComboBox<String> countryComboBox;
    @FXML
    public ComboBox<Product> productComboBox;

    CompanyRepository<Company<Product>> companyRepository = new CompanyRepository<>();
    ProductRepository<Product> productRepository = new ProductRepository<>();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        List<String> countries = CountryFileUtilis.getAllCountries();
        countryComboBox.getItems().add(null);
        countryComboBox.getItems().addAll(countries);

        productComboBox.getItems().add(null);
        productComboBox.getItems().addAll(productRepository.extractAllObjectsFromDatabase());

        idTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getId())));

        nameTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCompanyName()));

        countryTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCompanyCountry()));

        productTableColumn.setCellValueFactory(cellData -> {
            List<Product> products = cellData.getValue().getCompanyProducts();
            String productsString = products.stream().map(Product::toString).collect(Collectors.joining(", "));
            return new SimpleStringProperty(productsString);
        });

        saleGoalTableColumn.setCellValueFactory(cellData -> {
            Map<Product, Integer> salesMap = cellData.getValue().getSaleGoal().getNumberOfExcpectedSalesPerProduct();
            return new SimpleStringProperty(salesMap.toString());
        });

        companyTableView.setRowFactory(_ -> {
            TableRow<Company<Product>> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty()) ) {
                    Company<Product> company = row.getItem();
                    try {
                        showEditScreen(company, event);
                    } catch (LoadingFXMLFileException e) {
                        log.error(e.getMessage(), e);
                    }
                }
            });
            return row ;
        });
    }

    /**
     * Filtriramo podatke koji će se prikazati u tablici prema odabranim vrijdnostima kompanija.
     */

    public void filterCompanies() {
        List<Company<Product>> allCompanies = companyRepository.extractAllObjectsFromDatabase();

        String companyName = nameTextField.getText();
        if (!companyName.isEmpty()) {
            allCompanies = allCompanies.stream()
                    .filter(company -> company.getCompanyName().toLowerCase().
                            contains(companyName.trim().toLowerCase())).toList();
        }

        String countryName = countryComboBox.getValue();
        if (Optional.ofNullable(countryName).isPresent()) {
            allCompanies = allCompanies.stream().filter(company -> company.getCompanyCountry().
                    equals(countryName)).toList();
        }

        Product product = productComboBox.getValue();
        if (Optional.ofNullable(product).isPresent()) {
            allCompanies = allCompanies.stream().filter(company -> company.getCompanyProducts().
                    contains(product)).toList();
        }

        ObservableList<Company<Product>> companies = FXCollections.observableArrayList(allCompanies);
        companyTableView.setItems(companies);
    }

    /**
     * Mijenja trenutni ekran s scenom dodavanja nove kompanije.
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showAddCompanyScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/adminView/companiesAddScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Mijenja trenutni ekran s onim za mijenjanje podataka o tvrtki.
     * @param company Tvrtka kojoj želimo mijenjati podatke
     * @param event Događaj koji se dogodi prilikom pritiska miša, pomoću njega se dobiva stage i mijenja scena.
     * @throws LoadingFXMLFileException Baca iznimku ako se dogodi određena pogreška kod fxml datoteke.
     */

    private void showEditScreen(Company<Product> company, MouseEvent event) throws LoadingFXMLFileException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/hr/java/salesforecast/screens/adminView/companiesEditScreen.fxml"));
            Scene scene = new Scene(loader.load());

            CompanyEditController companyEditController = loader.getController();
            companyEditController.setData(company);

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            stage.setTitle("Edit Company");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            throw new LoadingFXMLFileException(MessagesEnum.FXML_LOAD_EXCEPTION.getMessage(), e);
        }
    }
}
