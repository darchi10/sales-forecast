package hr.java.salesforecast.controller.admin;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.exception.NameAlreadyExistsException;
import hr.java.salesforecast.model.ClothingProduct;
import hr.java.salesforecast.model.ElectronicProduct;
import hr.java.salesforecast.model.FurnitureProduct;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.recordlogger.ChangeRecordLogger;
import hr.java.salesforecast.recordlogger.ChangeRecordRepository;
import hr.java.salesforecast.repository.ClothingProductRepository;
import hr.java.salesforecast.repository.ElectronicProductRepository;
import hr.java.salesforecast.repository.FurnitureProductRepository;
import hr.java.salesforecast.repository.ProductRepository;
import hr.java.salesforecast.utilis.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Kontroler koji predstavlja ekran za dodavanje novih proizvoda.
 */

public class ProductAddController {
    private static final String CLOTHING = "Clothing";
    private static final String ELECTRONIC = "Electronic";
    private static final String FURNITURE = "Furniture";
    private static final String OBJECT_NAME = "Product";
    public static final String FIELD_CHANGED = "Added";
    public static final String ADD_PRODUCT = "Click yes if you want to Add Product!";
    private static final Logger log = LoggerFactory.getLogger(ProductAddController.class);
    @FXML
    public TextField nameTextField;
    @FXML
    public TextField salePriceTextField;
    @FXML
    public TextField productionCostTextField;
    @FXML
    public ComboBox<String> productComboBox;
    @FXML
    public TextField firstTextField;
    @FXML
    public TextField secondTetField;
    @FXML
    public Label firstLabel;
    @FXML
    public Label secondLabel;
    ProductRepository<Product> productRepository = new ProductRepository<>();
    ElectronicProductRepository<ElectronicProduct> electronicProductRepository = new ElectronicProductRepository<>();
    ClothingProductRepository<ClothingProduct> clothingProductRepository = new ClothingProductRepository<>();
    FurnitureProductRepository<FurnitureProduct> furnitureProductRepository = new FurnitureProductRepository<>();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        String[] productTypes = {CLOTHING, ELECTRONIC, FURNITURE};
        List<String> productTypesList = Arrays.asList(productTypes);
        productComboBox.getItems().addAll(productTypesList);
        firstTextField.setEditable(false);
        secondTetField.setEditable(false);
    }

    /**
     * Provjerava unsene podatke i stvara novi proizvod prema tim podatcima.
     */

    public void addProduct() {
        String name = nameTextField.getText();
        String salePriceString = salePriceTextField.getText();
        String productionCostString = productionCostTextField.getText();
        String firstTextFieldString = firstTextField.getText();
        String secondTextFieldString = secondTetField.getText();

        try{
            productAlreadExistsCheck(name);
        } catch (NameAlreadyExistsException e) {
            log.info(e.getMessage(), e);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Product add error");
            alert.setHeaderText("Unsuccessfull adding!");
            alert.setContentText(e.getMessage());
            alert.show();
            return;
        }

        if (!name.isEmpty() && !salePriceString.isEmpty() && !productionCostString.isEmpty() &&
                !firstTextFieldString.isEmpty() && !secondTextFieldString.isEmpty()) {
            if (Boolean.FALSE.equals(InputValidatorUtilis.validateBigDecimalNumber(salePriceString, log)) ||
                    Boolean.FALSE.equals(InputValidatorUtilis.validateBigDecimalNumber(productionCostString, log))) {
                return;
            }
            BigDecimal salePrice = new BigDecimal(salePriceString);
            BigDecimal productionCost = new BigDecimal(productionCostString);

            Product product = new Product(name, salePrice, productionCost);
            createProductSubtype(firstTextFieldString, secondTextFieldString, product);
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Product add");
            alert.setHeaderText("Unsuccessfull adding!");
            alert.setContentText("You have to fill all fields!");
            alert.show();
        }

    }

    /**
     * Stvara odabrani podtip proizvoda, može biti: <Code>ClothingProduct</Code>, <Code>ElectronicProduct</Code> i
     * <Code>FurnitureProduct</Code>.
     * @param firstTextFieldString Prvi <Code>TextField</Code> koji sadrži određeni podatak za određeni podtip.
     * @param secondTextFieldString Drugi <Code>TextField</Code> koji sadrži određeni podatak za određeni podtip.
     * @param product Proizvod koji smo stvorili prema dijeljenim informacijama.
     */

    private void createProductSubtype(String firstTextFieldString, String secondTextFieldString, Product product) {
        if (productComboBox.getValue().equals(ELECTRONIC)) {
            if (Boolean.FALSE.equals(InputValidatorUtilis.validateIntegerNumber(firstTextFieldString, log))) {
                return;
            }
            if (Boolean.FALSE.equals(InputValidatorUtilis.validateBigDecimalNumber(secondTextFieldString, log))) {
                return;
            }
            Integer warrantyMonths = Integer.parseInt(firstTextFieldString);
            BigDecimal powerUsage = new BigDecimal(secondTextFieldString);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, ADD_PRODUCT,
                    ButtonType.YES, ButtonType.NO);
            alert.showAndWait();

            if (alert.getResult() == ButtonType.YES) {
                electronicProductRepository.saveObjectToDatabase(new ElectronicProduct(product, warrantyMonths, powerUsage));

                ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger(
                        OBJECT_NAME, FIELD_CHANGED, "-", product.getProductName(),
                        UserSession.getInstance().getAccountType(), LocalDateTime.now());
                ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);

                successfullAddAlert();
            }
        } else if (productComboBox.getValue().equals(CLOTHING)) {
            String color = firstTextFieldString;
            String size = secondTextFieldString;

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, ADD_PRODUCT,
                    ButtonType.YES, ButtonType.NO);
            alert.showAndWait();

            if (alert.getResult() == ButtonType.YES) {
                clothingProductRepository.saveObjectToDatabase(new ClothingProduct(product, color, size));

                ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger(
                        OBJECT_NAME, FIELD_CHANGED, "-", product.getProductName(),
                        UserSession.getInstance().getAccountType(), LocalDateTime.now());
                ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);

                successfullAddAlert();
            }
        } else if (productComboBox.getValue().equals(FURNITURE)) {
            String material = firstTextFieldString;
            if (Boolean.FALSE.equals(InputValidatorUtilis.validateBigDecimalNumber(secondTextFieldString, log))) {
                return;
            }
            BigDecimal weight = new BigDecimal(secondTextFieldString);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, ADD_PRODUCT,
                    ButtonType.YES, ButtonType.NO);
            alert.showAndWait();

            if (alert.getResult() == ButtonType.YES) {
                furnitureProductRepository.saveObjectToDatabase(new FurnitureProduct(product, material, weight));

                ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger(
                        OBJECT_NAME, FIELD_CHANGED, "-", product.getProductName(),
                        UserSession.getInstance().getAccountType(), LocalDateTime.now());
                ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);

                successfullAddAlert();
            }
        }
    }

    /**
     * Provjerava da li ime proizvoda već postoji.
     * @param productName Ime koje se provjerava.
     * @return Vraća se <Code>false</Code> ako se ne koristi.
     * @throws NameAlreadyExistsException Baca se navedena iznimka ukoliko ime proizvoda već postoji.
     */

    private boolean productAlreadExistsCheck(String productName) throws NameAlreadyExistsException {
        List<Product> allProducts = productRepository.extractAllObjectsFromDatabase();
        for (Product product : allProducts) {
            if (product.getProductName().equalsIgnoreCase(productName)) {
                throw new NameAlreadyExistsException("Product with name: " + productName + " already exists!");
            }
        }
        return false;
    }

    /**
     * Stvara dijalog i obavještava korisnika o uspješnom kreiranom proizvodu.
     */

    private void successfullAddAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Product add");
        alert.setHeaderText("Product successfully saved!");
        alert.show();
        firstTextField.clear();
        secondTetField.clear();
        nameTextField.clear();
        salePriceTextField.clear();
        productionCostTextField.clear();
    }

    /**
     * Mijenja tekst <Code>Label</Code>-a i čisti sadržaj  <Code>TextField</Code>-ova prema
     * odabranoj vrsti proizvoda.
     */

    public void changeLabels() {
        firstTextField.setEditable(true);
        secondTetField.setEditable(true);
        ProductEditUtilis.changeLabels(firstTextField, secondTetField, productComboBox, firstLabel, secondLabel);
    }

    /**
     * Mijenja prikaz ekrana na ekran sa svim podatcima o proizvodima
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showSearchScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/adminView/productsSearchScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(MessagesEnum.FXML_LOAD_EXCEPTION.getMessage(), e);
        }
    }
}