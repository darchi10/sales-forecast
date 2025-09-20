package hr.java.salesforecast.controller.admin;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.exception.NameAlreadyExistsException;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Kontroler koji predstavlja ekran za dodavanje novih tvrtka u program.
 */

public class CompanyAddController {
    private static final Logger log = LoggerFactory.getLogger(CompanyAddController.class);
    public static final String COMPANY_ADD = "Company add";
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

    CompanyRepository<Company<Product>> companyRepository = new CompanyRepository<>();
    ProductRepository<Product> productRepository = new ProductRepository<>();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        List<String> countries = CountryFileUtilis.getAllCountries();
        countryComboBox.getItems().addAll(countries);
        String[] companyType = {"Clothing", "Electronic", "Furniture"};
        companyTypeComboBox.getItems().addAll(companyType);
    }

    /**
     * Provjerava i sprema novu tvrtku koju želimo unijeti.
     */

    public void addCompany() {
        String name = nameTextField.getText();
        String country = countryComboBox.getValue();
        List<Product> productList = productsListView.getItems().stream().toList();
        List<Pair<Product, Integer>> pairList = saleGoalListView.getItems().stream().toList();
        Map<Product, Integer> productMap = SaleGoal.getProductMapFromPair(saleGoalListView);

        boolean companyNameExists = false;
        try {
             companyNameAlreadyExists(name);
        } catch (NameAlreadyExistsException e) {
            log.info(e.getMessage(), e);
            companyNameExists = true;
        }

        if (companyNameExists) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(COMPANY_ADD);
            alert.setHeaderText("Unsuccessful adding!");
            alert.setContentText("Company with name: " + name + " already exists!");
            alert.show();
            return;
        }

        if (!name.isEmpty() && !country.isEmpty() && !productMap.isEmpty() && !productList.isEmpty()) {
            SaleGoal<Product, Integer> saleGoal = new SaleGoal<>(productMap);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Click yes if you want to Add Company!",
                    ButtonType.YES, ButtonType.NO);
            alert.showAndWait();

            if (alert.getResult() == ButtonType.YES) {
                companyRepository.saveObjectToDatabase(new Company<>(name, country, productList, saleGoal));
                ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger(
                        "Company", "Added", "-", name,
                        UserSession.getInstance().getAccountType(), LocalDateTime.now());
                ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);

                Alert alert2 = new Alert(Alert.AlertType.INFORMATION);
                alert2.setTitle(COMPANY_ADD);
                alert2.setHeaderText("Company successfully saved!");
                alert2.show();
                nameTextField.clear();
                numberOfSalesTextField.clear();
                saleGoalListView.getItems().removeAll(pairList);
                productsListView.getItems().removeAll();
            }
        }
        else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(COMPANY_ADD);
            alert.setHeaderText("Unsuccessfull adding!");
            alert.setContentText("You have to fill all fields!");
            alert.show();
        }
    }

    /**
     * Provjerava postoji li već neka tvrtka s istim nazivom.
     *
     * @param name Naziv tvrtke koji se provjerava.
     * @throws NameAlreadyExistsException Ukoliko naziv tvrtke već postoji baca se iznimka.
     */

    private void companyNameAlreadyExists(String name) throws NameAlreadyExistsException {
        List<Company<Product>> allCompanies = companyRepository.extractAllObjectsFromDatabase();
        for (Company<Product> company : allCompanies) {
            if (company.getCompanyName().equalsIgnoreCase(name)) {
                throw new NameAlreadyExistsException("Company with name " + name + " already exists!");
            }
        }
    }

    /**
     * Dodaje proizvod u <Code>ListView</Code> u kojemu su spremljeni svi proizvodi koje želimo da tvrtka posjeduje.
     */

    public void addProduct() {
        if (Optional.ofNullable(productComboBox.getValue()).isPresent()) {
            productsListView.getItems().add(productComboBox.getValue());
            productSaleGoalComboBox.getItems().add(productComboBox.getValue());
            productComboBox.getItems().remove(productComboBox.getValue());
        }
    }

    /**
     * Briše zadnji dodan proizvod iz <Code>ListView</Code>-a ukoliko on postoji.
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
            if ((choosedType.equals("Clothing") && product instanceof ClothingProduct) ||
                    (choosedType.equals("Electronic") && product instanceof ElectronicProduct) ||
                    (choosedType.equals("Furniture") && product instanceof FurnitureProduct)) {

                productComboBox.getItems().add(product);
            }
        }
    }

    /**
     * Prikazuje ekran s podatcima o svim postojećim tvrtkama
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showCompanySearchScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/adminView/companiesScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(MessagesEnum.FXML_LOAD_EXCEPTION.getMessage(), e);
        }
    }
}
