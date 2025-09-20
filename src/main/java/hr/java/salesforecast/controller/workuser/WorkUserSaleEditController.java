package hr.java.salesforecast.controller.workuser;

import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.model.*;
import hr.java.salesforecast.recordlogger.ChangeRecordLogger;
import hr.java.salesforecast.recordlogger.ChangeRecordRepository;
import hr.java.salesforecast.repository.SaleRepository;
import hr.java.salesforecast.repository.TaxRepository;
import hr.java.salesforecast.repository.WorkUserRepository;
import hr.java.salesforecast.utilis.ErrorMessagesGenerator;
import hr.java.salesforecast.utilis.InputValidatorUtilis;
import hr.java.salesforecast.utilis.ScreenChangerUtilis;
import hr.java.salesforecast.utilis.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Kontroler koji predstavlja ekran za mijenjanje podataka odabrane prodaje.
 */

public class WorkUserSaleEditController {
    private static final Logger log = LoggerFactory.getLogger(WorkUserSaleEditController.class);
    private static final String OBJECT_NAME = "Sale";
    @FXML
    public ComboBox<Product> productComboBox;
    @FXML
    public TextField quantityTextField;
    @FXML
    public DatePicker datePicker;
    @FXML
    public ComboBox<Tax> taxComboBox;

    private Sale sale;

    WorkUserRepository<WorkUser> workUserRepository = new WorkUserRepository<>();
    SaleRepository<Sale> saleRepository = new SaleRepository<>();
    TaxRepository taxRepository = new TaxRepository();
    Company<Product> company = workUserRepository.extractCompanyFromWorkUserUsername(UserSession.getInstance().getUsername()).get();

    /**
     * Postavlja sve <Code>TextField</Code>-ove i <Code>ComboBox</Code>-eve na postojeće podatke iz navedene
     * prodaje.
     * @param sale Prodaja prema kojoj se postavljaju podatci.
     */

    public void setData(Sale sale) {
        this.sale = sale;
        quantityTextField.setText(sale.getQuantity().toString());
        productComboBox.getSelectionModel().select(sale.getProduct());
        datePicker.setValue(sale.getDateOfSale());
        taxComboBox.getSelectionModel().select(sale.getTax());
    }

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        productComboBox.getItems().addAll(company.getCompanyProducts());
        taxComboBox.getItems().addAll(taxRepository.extractAllObjectsFromDatabase());
    }

    /**
     * Provjerava i mijenja prijašnje podatke o prodaji s onima koje smo unijeli, tj. promjenili.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void editSale(ActionEvent event) {
        StringBuilder errors = ErrorMessagesGenerator.generateSaleEditErrors(quantityTextField);
        List<ChangeRecordLogger> changes = new ArrayList<>();

        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Edit was unsuccessfull");
            alert.setContentText(errors.toString());
            alert.show();
            return;
        }

        updateSaleField(changes, "Product", sale.getProduct().getProductName(), productComboBox.getValue().getProductName());
        sale.setProduct(productComboBox.getValue());

        updateSaleField(changes, "Date", sale.getDateOfSale().toString(), datePicker.getValue().toString());
        sale.setDateOfSale(datePicker.getValue());

        updateSaleField(changes, "Tax", sale.getTax().toString(), taxComboBox.getValue().toString());
        sale.setTax(taxComboBox.getValue());

        if (Boolean.FALSE.equals(InputValidatorUtilis.validateIntegerNumber(quantityTextField.getText(), log))) {
            return;
        }
        updateSaleField(changes, "Quantity", sale.getQuantity().toString(), quantityTextField.getText());
        sale.setQuantity(Integer.parseInt(quantityTextField.getText()));

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Click yes if you want to change!",
                ButtonType.YES, ButtonType.NO);
        alert.showAndWait();

        if (alert.getResult() == ButtonType.YES) {
            saleRepository.updateInDatabase(sale);
            for (ChangeRecordLogger changeRecordLogger : changes) {
                if (changeRecordLogger.hasData()) {
                    ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);
                }
            }
            showSearchScreen(event);
        }
    }

    /**
     * Provjerava jesmo li promjenili određenu varijablu objekte te promjenu dodaju u listu.
     * @param changes Sve promjene koje su se dogodile, dodajemo promjenu u listu ako se dogodila.
     * @param fieldName Naziv polja koji se je promjenio.
     * @param oldValue Stara vrijednost toga polja.
     * @param newValue Nova vrijednost toga polja.
     */

    private void updateSaleField(List<ChangeRecordLogger> changes, String fieldName,
                                    String oldValue, String newValue) {
        if (!Objects.equals(oldValue, newValue)) {
            ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger();
            changeRecordLogger.setData(OBJECT_NAME + ": " + sale.getCompany().getCompanyName(), fieldName,
                    oldValue, newValue, UserSession.getInstance().getAccountType(), LocalDateTime.now());
            changes.add(changeRecordLogger);
        }
    }

    /**
     * Provjerava i briše objekt koji se mijenja ukoliko nema pogrešaka.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void removeSale(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Click yes if you want to delete this sale!",
                ButtonType.YES, ButtonType.NO);
        alert.showAndWait();

        if (alert.getResult() == ButtonType.YES) {
            saleRepository.removeObjectFromDatabase(sale);
            ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger(
                    OBJECT_NAME, "Removed", sale.toString(), "-",
                    UserSession.getInstance().getAccountType(), LocalDateTime.now());
            ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);
            showSearchScreen(event);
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
