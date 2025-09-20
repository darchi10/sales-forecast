package hr.java.salesforecast.controller.workuser;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.model.Company;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.model.Sale;
import hr.java.salesforecast.model.WorkUser;
import hr.java.salesforecast.repository.SaleRepository;
import hr.java.salesforecast.repository.WorkUserRepository;
import hr.java.salesforecast.utilis.ScreenChangerUtilis;
import hr.java.salesforecast.utilis.UserSession;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Kontroler koji predstavlja ekran za prikaz svih postojećih prodaja kompanije za koju <Code>WorkUser</Code> radi.
 */

public class WorkUserSaleController {
    private static final Logger log = LoggerFactory.getLogger(WorkUserSaleController.class);
    @FXML
    public TableView<Sale> salesTableView;
    @FXML
    public TableColumn<Sale, String> productTableColumn;
    @FXML
    public TableColumn<Sale, String> quantityTableColumn;
    @FXML
    public TableColumn<Sale, String> dateTableColumn;
    @FXML
    public TableColumn<Sale, String> taxTableColumn;
    @FXML
    public TextField quantityTextField;
    @FXML
    public ComboBox<Product> productComboBox;
    @FXML
    public DatePicker dateFromDatePicker;
    @FXML
    public DatePicker dateToDatePicker;
    @FXML
    public Label companyLabel;

    WorkUserRepository<WorkUser> workUserRepository = new WorkUserRepository<>();
    SaleRepository<Sale> saleRepository = new SaleRepository<>();
    Company<Product> company = workUserRepository.extractCompanyFromWorkUserUsername(UserSession.getInstance().
            getUsername()).get();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        companyLabel.setText("Displayed data for the company " + company.getCompanyName());
        productComboBox.getItems().add(null);
        productComboBox.getItems().addAll(company.getCompanyProducts());

        productTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getProduct().getProductName()));
        quantityTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().getQuantity())));
        dateTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDateOfSale().toString()));
        taxTableColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTax().toString()));

        salesTableView.setRowFactory(_ -> {
            TableRow<Sale> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty()) ) {
                    Sale sale = row.getItem();
                    try {
                        showEditScreen(sale, event);
                    } catch (LoadingFXMLFileException e) {
                        log.error(e.getMessage(), e);
                    }
                }
            });
            return row ;
        });
    }

    /**
     * Filtriramo podatke koji će se prikazati u tablici prema odabranim vrijdnostima prodaja.
     */

    public void filter() {
        List<Sale> allSales = saleRepository.extractAllObjectsFromDatabase();
        allSales = allSales.stream().filter(sale -> sale.getCompany().equals(company)).toList();

        LocalDate dateFrom = dateFromDatePicker.getValue();
        if (Optional.ofNullable(dateFrom).isPresent()) {
            allSales = allSales.stream().filter(sale -> sale.getDateOfSale().isAfter(dateFrom)).toList();
        }

        LocalDate dateTo = dateToDatePicker.getValue();
        if (Optional.ofNullable(dateTo).isPresent()) {
            allSales = allSales.stream().filter(sale -> sale.getDateOfSale().isBefore(dateTo)).toList();
        }

        String minimumQuantityString = quantityTextField.getText();
        if (!minimumQuantityString.isEmpty()) {
            Integer minimumQuantity = Integer.parseInt(minimumQuantityString);
            allSales = allSales.stream().filter(sale -> sale.getQuantity() > minimumQuantity).toList();
        }

        Product product = productComboBox.getValue();
        if (Optional.ofNullable(product).isPresent()) {
            allSales = allSales.stream().filter(sale -> sale.getProduct().equals(product)).toList();
        }

        ObservableList<Sale> saleObservableList = FXCollections.observableArrayList(allSales);
        salesTableView.getItems().setAll(saleObservableList);
    }

    /**
     * Mijenja ekran na ekran za dodavanje novih prodaja.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showAddNewSaleScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/workUserView/workUserSaleAddScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Mijenja prikaz ekrana na ekran za mijenje podatke o određenoj kliknutoj prodaji.
     * @param sale Prodaja koja se želi promjeniti.
     * @param event Događaj koji se dogodi prilikom pritiska miša, pomoću njega se dobiva stage i mijenja scena.
     * @throws LoadingFXMLFileException Baca se ukoliko dođe do greške s FXML datotekom
     */

    private void showEditScreen(Sale sale, MouseEvent event) throws LoadingFXMLFileException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/hr/java/salesforecast/screens/workUserView/workUserSaleEditScreen.fxml"));
            Scene scene = new Scene(loader.load());

            WorkUserSaleEditController workUserSaleEditController = loader.getController();
            workUserSaleEditController.setData(sale);

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            stage.setTitle("Edit Sale");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            throw new LoadingFXMLFileException(MessagesEnum.FXML_LOAD_EXCEPTION.getMessage(), e);
        }
    }
}
