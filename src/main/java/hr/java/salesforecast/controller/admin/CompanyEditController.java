package hr.java.salesforecast.controller.admin;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.model.*;
import hr.java.salesforecast.recordlogger.ChangeRecordLogger;
import hr.java.salesforecast.recordlogger.ChangeRecordRepository;
import hr.java.salesforecast.repository.CompanyRepository;
import hr.java.salesforecast.repository.ProductRepository;
import hr.java.salesforecast.utilis.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Kontroler koji predstavlja ekran za mijenjanje podatka postojeće tvrtke.
 */

public class CompanyEditController {
    public static final String OBJECT_NAME = "Company";
    public static final String TYPE_CLOTHING = "Clothing";
    public static final String TYPE_ELECTRONIC = "Electronic";
    public static final String TYPE_FURNITURE = "Furniture";
    private static final Logger log = LoggerFactory.getLogger(CompanyEditController.class);
    @FXML
    public Label titleLabel;
    @FXML
    public ComboBox<Product> productComboBox;
    @FXML
    public ListView<Product> productsListView;
    @FXML
    public TextField nameTextField;
    @FXML
    public ComboBox<String> countryComboBox;
    @FXML
    public ComboBox<Product> productSaleGoalComboBox;
    @FXML
    public TextField numberOfSalesTextField;
    @FXML
    public ListView<Pair<Product, Integer>> saleGoalListView;
    @FXML
    public ComboBox<String> companyTypeComboBox;

    ProductRepository<Product> productRepository = new ProductRepository<>();
    CompanyRepository<Company<Product>> companyRepository = new CompanyRepository<>();
    private Company<Product> company;

    /**
     * Popunjuje podatke (<Code>TextField</Code>-ove, <Code>ComboBox</Code>-ove itd.) s postojećim
     * podatcima o tvrtki koju želimo promjeniti.
     * @param company Tvrtka koju smo odabrali u <Code>TableView</Code>-u i koju želimo promjeniti.
     */

    public void setData(Company<Product> company) {
        this.company = company;
        nameTextField.setText(company.getCompanyName());
        countryComboBox.getSelectionModel().select(company.getCompanyCountry());
        productsListView.getItems().addAll(company.getCompanyProducts());
        companyTypeComboBox.getSelectionModel().select(CompanyEditUtilis.detectCompanyType(company));

        List<Product> allProducts = productRepository.extractAllObjectsFromDatabase();
        for (Product product : allProducts) {
            product = product.findOutWhatTypeOfProduct();
            if (Boolean.TRUE.equals(CompanyEditUtilis.matchesCompanyType(product, CompanyEditUtilis.detectCompanyType(company)))) {
                for (Product productListView : productsListView.getItems()) {
                    if (!productListView.getProductName().equals(product.getProductName())) {
                        productComboBox.getItems().add(product);
                    }
                }
            }
        }

        Map<Product, Integer> saleGoalMap = company.getSaleGoal().getNumberOfExcpectedSalesPerProduct();
        List<Pair<Product, Integer>> pairList = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : saleGoalMap.entrySet()) {
            pairList.add(new Pair<>(entry.getKey(), entry.getValue()));
        }
        saleGoalListView.getItems().addAll(pairList);
    }

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        countryComboBox.getItems().addAll(CountryFileUtilis.getAllCountries());
        companyTypeComboBox.getItems().addAll(TYPE_ELECTRONIC, TYPE_FURNITURE, TYPE_CLOTHING);
    }

    /**
     * Provjerava i mijenja prijašnje podatke o tvrtki s onima koje smo unijeli, tj. promjenili.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void editCompany(ActionEvent event) {
        StringBuilder errorMessage = ErrorMessagesGenerator.generateCompanyEditErrors(company, nameTextField, productsListView, saleGoalListView);
        List<ChangeRecordLogger> changes = new ArrayList<>();

        updateCompanyField(changes, "Name", company.getCompanyName(), nameTextField.getText());
        company.setCompanyName(nameTextField.getText());

        updateCompanyField(changes, "Country", company.getCompanyCountry(), countryComboBox.getValue());
        company.setCompanyCountry(countryComboBox.getValue());

        List<Product> productList = new ArrayList<>(productsListView.getItems());

        updateCompanyField(changes, "Products", company.getCompanyProducts().toString(), productList.toString());
        company.setCompanyProducts(new ArrayList<>(productsListView.getItems()));

        Map<Product, Integer> productMap = SaleGoal.getProductMapFromPair(saleGoalListView);

        updateCompanyField(changes, "Sale goal", company.getSaleGoal().toString(), productMap.toString());
        company.setSaleGoal(new SaleGoal<>(productMap));

        if (!errorMessage.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Edit was unsuccessful");
            alert.setContentText(errorMessage.toString());
            alert.show();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Click yes if you want to change!",
                ButtonType.YES, ButtonType.NO);
        alert.showAndWait();

        if (alert.getResult() == ButtonType.YES) {
            companyRepository.updateInDatabase(company);
            for (ChangeRecordLogger changeRecordLogger : changes) {
                if (changeRecordLogger.hasData()) {
                    ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);
                }
            }

            showCompanySearchScreen(event);
        }
    }

    /**
     * Provjerava jesmo li promjenili određenu varijablu objekte te promjenu dodaju u listu.
     * @param changes Sve promjene koje su se dogodile, dodajemo promjenu u listu ako se dogodila.
     * @param fieldName Naziv polja koji se je promjenio.
     * @param oldValue Stara vrijednost toga polja.
     * @param newValue Nova vrijednost toga polja.
     */

    private void updateCompanyField(List<ChangeRecordLogger> changes, String fieldName,
                                    String oldValue, String newValue) {
        if (!Objects.equals(oldValue, newValue)) {
            ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger();
            changeRecordLogger.setData(OBJECT_NAME + ": " + company.getCompanyName(), fieldName, oldValue, newValue,
                    UserSession.getInstance().getAccountType(), LocalDateTime.now());
            changes.add(changeRecordLogger);
        }
    }

    /**
     * Provjeravamo koristi li se negdje ovaj objekt tvrtke, ako ne onda ga brišemo.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void removeCompany(ActionEvent event) {
        StringBuilder errorMessage = ErrorMessagesGenerator.generateCompanyEditRemovalErrors(company);

        if (!errorMessage.isEmpty()) {
            ErrorMessagesGenerator.showRemoveError(errorMessage);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Click yes if you want to delete this company!",
                ButtonType.YES, ButtonType.NO);
        alert.showAndWait();

        if (alert.getResult() == ButtonType.YES) {
            companyRepository.removeObjectFromDatabase(company);
            ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger(
                    OBJECT_NAME, "Removed", company.getCompanyName(), "-",
                    UserSession.getInstance().getAccountType(), LocalDateTime.now());
            ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);
            showCompanySearchScreen(event);
        }
    }

    /**
     * Dodajemo proizvod u <Code>ListView</Code> svih proizvoda koje tvrtke ima.
     */

    public void addProduct() {
        if (Optional.ofNullable(productComboBox.getValue()).isPresent()) {
            productsListView.getItems().add(productComboBox.getValue());
            productSaleGoalComboBox.getItems().add(productComboBox.getValue());
            productComboBox.getItems().remove(productComboBox.getValue());
        }
    }

    /**
     * Briše proizvod iz <Code>ListView</Code>-a proizvoda tvrtke.
     */

    public void removeProduct() {
        if (!productsListView.getItems().isEmpty()) {
            productSaleGoalComboBox.getItems().remove(productsListView.getItems().getLast());
            saleGoalListView.getItems().removeIf(pair -> pair.getKey().equals(productsListView.getItems().getLast()));
            productComboBox.getItems().add(productsListView.getItems().getLast());
            productsListView.getItems().removeLast();
        }
    }

    /**
     * Dodaje broj očekivanih prodaja određenog proizvoda u <Code>ListView</Code>.
     */

    public void addSaleGoal() {
        if (Optional.ofNullable(productSaleGoalComboBox.getValue()).isPresent() &&
                !numberOfSalesTextField.getText().isEmpty()) {
            if (Boolean.FALSE.equals(InputValidatorUtilis.validateIntegerNumber(numberOfSalesTextField.getText(), log))) {
                return;
            }
            Integer number = Integer.parseInt(numberOfSalesTextField.getText());
            Pair<Product, Integer> pair = new Pair<>(productSaleGoalComboBox.getValue(), number);
            productSaleGoalComboBox.getItems().remove(productSaleGoalComboBox.getValue());
            saleGoalListView.getItems().add(pair);
        }
    }

    /**
     * Briše zadnji dodani broj očekivanih prodaja proizvoda ako postoji.
     */

    public void removeSaleGoal() {
        if (!saleGoalListView.getItems().isEmpty()) {
            productSaleGoalComboBox.getItems().add(saleGoalListView.getItems().getLast().getKey());
            saleGoalListView.getItems().removeLast();
        }
    }

    /**
     * Mijenja opcije odabira <Code>ComboBox</Code> proizvoda prema odabranoj vrsti proizvoda
     * koju tvrtka proizvodi.
     */

    public void changeProductComboBox() {
        productsListView.getItems().clear();
        productComboBox.getItems().clear();
        productSaleGoalComboBox.getItems().clear();
        saleGoalListView.getItems().clear();

        List<Product> allProducts = productRepository.extractAllObjectsFromDatabase();
        String choosedType = companyTypeComboBox.getValue();
        for (Product product : allProducts) {
            product = product.findOutWhatTypeOfProduct();
            if (Boolean.TRUE.equals(CompanyEditUtilis.matchesCompanyType(product, choosedType))) {
                productComboBox.getItems().add(product);
            }
        }
    }

    /**
     * Prikazuje ekran s podatcima o svim postojećim tvrtkama
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showCompanySearchScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/adminView/companiesScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(MessagesEnum.FXML_LOAD_EXCEPTION.getMessage(), e);
        }
    }
}
