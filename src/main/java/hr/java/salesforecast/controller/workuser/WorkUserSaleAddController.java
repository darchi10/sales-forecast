package hr.java.salesforecast.controller.workuser;

import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.model.*;
import hr.java.salesforecast.recordlogger.ChangeRecordLogger;
import hr.java.salesforecast.recordlogger.ChangeRecordRepository;
import hr.java.salesforecast.repository.SaleRepository;
import hr.java.salesforecast.repository.TaxRepository;
import hr.java.salesforecast.repository.WorkUserRepository;
import hr.java.salesforecast.utilis.InputValidatorUtilis;
import hr.java.salesforecast.utilis.ScreenChangerUtilis;
import hr.java.salesforecast.utilis.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Kontroler koji predstavlja ekran za dodavanje novih prodaja kompanije <Code>WorkUser</Code>-a.
 */

public class WorkUserSaleAddController {
    private static final Logger log = LoggerFactory.getLogger(WorkUserSaleAddController.class);
    @FXML
    public ComboBox<Product> productComboBox;
    @FXML
    public TextField quantityTextField;
    @FXML
    public DatePicker datePicker;
    @FXML
    public ComboBox<Tax> taxComboBox;

    WorkUserRepository<WorkUser> workUserRepository = new WorkUserRepository<>();
    SaleRepository<Sale> saleRepository = new SaleRepository<>();
    TaxRepository taxRepository = new TaxRepository();
    Company<Product> company = workUserRepository.extractCompanyFromWorkUserUsername(UserSession.getInstance().getUsername()).get();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        productComboBox.getItems().addAll(company.getCompanyProducts());
        taxComboBox.getItems().addAll(taxRepository.extractAllObjectsFromDatabase());
    }

    /**
     * Provjerava unose i stvara novu prodaju na temelju unesenih podataka.
     */

    public void add() {
        Product product = productComboBox.getValue();
        String quantityString = quantityTextField.getText();
        LocalDate localDate = datePicker.getValue();
        Tax tax = taxComboBox.getValue();

        if (Optional.ofNullable(product).isPresent() && !quantityString.isEmpty() && Optional.ofNullable(tax).isPresent()
                && Optional.ofNullable(localDate).isPresent()) {
            if (Boolean.FALSE.equals(InputValidatorUtilis.validateIntegerNumber(quantityString, log))) {
                return;
            }
            Integer quantity = Integer.parseInt(quantityString);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Click yes if you want to Add Sale!",
                    ButtonType.YES, ButtonType.NO);
            alert.showAndWait();

            if (alert.getResult() == ButtonType.YES) {
                Sale sale = new Sale.Builder().withCompany(company).withQuantity(quantity).withProduct(product).
                        withDateOfSale(localDate).withTax(tax).build();
                saleRepository.saveObjectToDatabase(sale);

                ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger(
                        "Sale", "Added", "-", sale.toString(),
                        UserSession.getInstance().getAccountType(), LocalDateTime.now());
                ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);

                Alert alert2 = new Alert(Alert.AlertType.INFORMATION);
                alert2.setHeaderText("Success");
                alert2.setContentText("Sale has been added!");
                alert2.show();
                quantityTextField.clear();
            }
        }
        else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Failure");
            alert.setContentText("All fields must be filled!");
            alert.show();
        }
    }

    /**
     * Mijenja ekran na ekran koji prikazuje podatke o svim obavljenim prodajama.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showSearchScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/workUserView/workUserSaleScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }
}
