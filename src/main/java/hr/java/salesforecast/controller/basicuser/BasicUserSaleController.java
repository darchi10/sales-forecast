package hr.java.salesforecast.controller.basicuser;

import hr.java.salesforecast.model.Company;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.model.Sale;
import hr.java.salesforecast.repository.CompanyRepository;
import hr.java.salesforecast.repository.ProductRepository;
import hr.java.salesforecast.repository.SaleRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Predstavlja kontroler koji prikazuje ekran s podatcima o svim prodajama.
 */

public class BasicUserSaleController {
    @FXML
    public TableView<Sale> salesTableView;
    @FXML
    public TableColumn<Sale, String> companyTableColumn;
    @FXML
    public TableColumn<Sale, String> productTableColumn;
    @FXML
    public TableColumn<Sale, String> quantityTableColumn;
    @FXML
    public TableColumn<Sale, String> dateTableColumn;
    @FXML
    public TableColumn<Sale, String> taxTableColumn;
    @FXML
    public ComboBox<Company<Product>> companyComboBox;
    @FXML
    public TextField quantityTextField;
    @FXML
    public ComboBox<Product> productComboBox;
    @FXML
    public DatePicker dateFromDatePicker;
    @FXML
    public DatePicker dateToDatePicker;

    CompanyRepository<Company<Product>> companyRepository = new CompanyRepository<>();
    ProductRepository<Product> productRepository = new ProductRepository<>();
    SaleRepository<Sale> saleRepository = new SaleRepository<>();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo combobox-eve i tableview.
     */

    public void initialize() {
        companyComboBox.getItems().add(null);
        companyComboBox.getItems().addAll(companyRepository.extractAllObjectsFromDatabase());
        productComboBox.getItems().add(null);
        productComboBox.getItems().addAll(productRepository.extractAllObjectsFromDatabase());

        companyTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCompany().getCompanyName()));
        dateTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDateOfSale().toString()));
        taxTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTax().toString()));
        productTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getProduct().getProductName()));
        quantityTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getQuantity().toString()));
    }

    /**
     * Filtriramo podatke koji će se prikazati u tablici prema odabranim vrijdnostima.
     */

    public void filter() {
        List<Sale> saleList = saleRepository.extractAllObjectsFromDatabase();

        Company<Product> company = companyComboBox.getValue();
        if (Optional.ofNullable(company).isPresent()) {
            saleList = saleList.stream().filter(sale -> sale.getCompany().equals(company)).toList();
        }

        LocalDate dateFrom = dateFromDatePicker.getValue();
        if (Optional.ofNullable(dateFrom).isPresent()) {
            saleList = saleList.stream().filter(sale -> sale.getDateOfSale().isAfter(dateFrom)).toList();
        }

        LocalDate dateTo = dateToDatePicker.getValue();
        if (Optional.ofNullable(dateTo).isPresent()) {
            saleList = saleList.stream().filter(sale -> sale.getDateOfSale().isBefore(dateTo)).toList();
        }

        String minimumQuantityString = quantityTextField.getText();
        if (!minimumQuantityString.isEmpty()) {
            Integer minimumQuantity = Integer.parseInt(minimumQuantityString);
            saleList = saleList.stream().filter(sale -> sale.getQuantity() > minimumQuantity).toList();
        }

        Product product = productComboBox.getValue();
        if (Optional.ofNullable(product).isPresent()) {
            saleList = saleList.stream().filter(sale -> sale.getProduct().equals(product)).toList();
        }

        ObservableList<Sale> saleObservableList = FXCollections.observableList(saleList);
        salesTableView.setItems(saleObservableList);
    }
}
