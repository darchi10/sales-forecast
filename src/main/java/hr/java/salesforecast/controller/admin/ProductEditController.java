package hr.java.salesforecast.controller.admin;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.model.*;
import hr.java.salesforecast.recordlogger.ChangeRecordLogger;
import hr.java.salesforecast.recordlogger.ChangeRecordRepository;
import hr.java.salesforecast.repository.ProductRepository;
import hr.java.salesforecast.utilis.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Kontroler koji predstavlja ekran za promjenu podataka postojećih proizvoda.
 */

public class ProductEditController {
    private static final Logger log = LoggerFactory.getLogger(ProductEditController.class);
    private static final String CLOTHING = "Clothing";
    private static final String ELECTRONIC = "Electronic";
    private static final String FURNITURE = "Furniture";
    private static final String OBJECT_NAME = "Product";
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

    private Product product;
    ProductRepository<Product> productRepository = new ProductRepository<>();

    /**
     * Postavlja sve <Code>TextField</Code>-ove i <Code>ComboBox</Code>-eve na postojeće podatke iz navedenog
     * proizvoda.
     * @param product Proizvod prema kojem se postavljaju podatci.
     */

    public void setData(Product product) {
        this.product = product;
        nameTextField.setText(product.getProductName());

        Product productToCompare = product.findOutWhatTypeOfProduct();
        if (productToCompare instanceof ElectronicProduct electronicProduct) {
            productComboBox.getSelectionModel().select(ELECTRONIC);
            changeLabels();
            firstTextField.setText(electronicProduct.getWarrantyMonths().toString());
            secondTetField.setText(electronicProduct.getPowerUsage().toString());
        } else if (productToCompare instanceof FurnitureProduct furnitureProduct) {
            productComboBox.getSelectionModel().select(FURNITURE);
            changeLabels();
            firstTextField.setText(furnitureProduct.getMaterial());
            secondTetField.setText(String.valueOf(furnitureProduct.getWeight()));
        } else if (productToCompare instanceof ClothingProduct clothingProduct) {
            productComboBox.getSelectionModel().select(CLOTHING);
            changeLabels();
            firstTextField.setText(clothingProduct.getColor());
            secondTetField.setText(clothingProduct.getSize());
        }

        salePriceTextField.setText(String.valueOf(product.getSalePrice()));
        productionCostTextField.setText(String.valueOf(product.getProductionCost()));
    }

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        String[] productTypes = {CLOTHING, ELECTRONIC, FURNITURE};
        List<String> productTypesList = Arrays.asList(productTypes);
        productComboBox.getItems().addAll(productTypesList);
        productComboBox.setDisable(true);
    }

    /**
     * Provjerava i mijenja prijašnje podatke o proizvodu s onima koje smo unijeli, tj. promjenili.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void editProduct(ActionEvent event) {
        product = product.findOutWhatTypeOfProduct();
        List<ChangeRecordLogger> changes = new ArrayList<>();

        StringBuilder errors = ErrorMessagesGenerator.checkForAllProductData(nameTextField, salePriceTextField,
                productionCostTextField, firstTextField, secondTetField);

        if (showErrorsAlert(errors)) return;

        updateProductField(changes, "Name", product.getProductName(), nameTextField.getText());
        product.setProductName(nameTextField.getText());

        if (Boolean.FALSE.equals(InputValidatorUtilis.validateBigDecimalNumber(salePriceTextField.getText(), log))) {
            return;
        }
        updateProductField(changes, "Sale price", product.getSalePrice().toString(), salePriceTextField.getText());
        product.setSalePrice(new BigDecimal(salePriceTextField.getText()));

        if (Boolean.FALSE.equals(InputValidatorUtilis.validateBigDecimalNumber(productionCostTextField.getText(), log))) {
            return;
        }
        updateProductField(changes, "Production cost", product.getProductionCost().toString(), productionCostTextField.getText());
        product.setProductionCost(new BigDecimal(productionCostTextField.getText()));

        updateElectronicProduct(product, changes, event);

        updateClothingProduct(product, changes, event);

        updateFurnitureProduct(product, changes, event);
    }

    /**
     * Provjerava jesmo li promjenili određenu varijablu objekte te promjenu dodaju u listu.
     * @param changes Sve promjene koje su se dogodile, dodajemo promjenu u listu ako se dogodila.
     * @param fieldName Naziv polja koji se je promjenio.
     * @param oldValue Stara vrijednost toga polja.
     * @param newValue Nova vrijednost toga polja.
     */

    private void updateProductField(List<ChangeRecordLogger> changes, String fieldName, String oldValue, String newValue) {
        if (!Objects.equals(oldValue, newValue)) {
            ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger();
            changeRecordLogger.setData(OBJECT_NAME + ": " + product.getProductName(), fieldName, oldValue, newValue,
                    UserSession.getInstance().getAccountType(), LocalDateTime.now());
            changes.add(changeRecordLogger);
        }
    }

    /**
     * Provjerava je li proizvod instanca klase <Code>ElectronicProduct</Code> i prema tome zabilježava 
     * promjene podataka.
     * @param product Proizvod koji se provjerava i mijenja.
     * @param changes Sve pormjene koje su se napravile.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    private void updateElectronicProduct(Product product, List<ChangeRecordLogger> changes, ActionEvent event) {
        if (product instanceof ElectronicProduct electronicProduct) {
            if (Boolean.FALSE.equals(InputValidatorUtilis.validateIntegerNumber(firstTextField.getText(), log))) {
                return;
            }
            updateProductField(changes, "Warranty months", electronicProduct.getWarrantyMonths().toString(), firstTextField.getText());
            electronicProduct.setWarrantyMonths(Integer.parseInt(firstTextField.getText()));

            if (Boolean.FALSE.equals(InputValidatorUtilis.validateBigDecimalNumber(secondTetField.getText(), log))) {
                return;
            }
            updateProductField(changes, "Power usage", electronicProduct.getPowerUsage().toString(), secondTetField.getText());
            electronicProduct.setPowerUsage(new BigDecimal(secondTetField.getText()));

            ProductEditUtilis.addProductsChangesToThread(changes);

            checkSureChangeAlert(event, electronicProduct);
        }
    }

    /**
     * Provjerava je li proizvod instanca klase <Code>ClothingProduct</Code> i prema tome zabilježava 
     * promjene podataka.
     * @param product Proizvod koji se provjerava i mijenja.
     * @param changes Sve pormjene koje su se napravile.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    private void updateClothingProduct(Product product, List<ChangeRecordLogger> changes, ActionEvent event) {
        if (product instanceof ClothingProduct clothingProduct) {
            updateProductField(changes, "Color", clothingProduct.getColor(), firstTextField.getText());
            clothingProduct.setColor(firstTextField.getText());

            updateProductField(changes, "Size", clothingProduct.getSize(), secondTetField.getText());
            clothingProduct.setSize(secondTetField.getText());

            ProductEditUtilis.addProductsChangesToThread(changes);

            checkSureChangeAlert(event, clothingProduct);
        }
    }

    /**
     * Provjerava je li proizvod instanca klase <Code>FurnitureProduct</Code> i prema tome zabilježava 
     * promjene podataka.
     * @param product Proizvod koji se provjerava i mijenja.
     * @param changes Sve pormjene koje su se napravile.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    private void updateFurnitureProduct(Product product, List<ChangeRecordLogger> changes, ActionEvent event) {
        if (product instanceof FurnitureProduct furnitureProduct) {
            updateProductField(changes, "Material", furnitureProduct.getMaterial(), firstTextField.getText());
            furnitureProduct.setMaterial(firstTextField.getText());

            if (Boolean.FALSE.equals(InputValidatorUtilis.validateBigDecimalNumber(secondTetField.getText(), log))) {
                return;
            }
            updateProductField(changes, "Weight", furnitureProduct.getWeight().toString(), secondTetField.getText());
            furnitureProduct.setWeight(new BigDecimal(secondTetField.getText()));

            ProductEditUtilis.addProductsChangesToThread(changes);

            checkSureChangeAlert(event, furnitureProduct);
        }
    }

    /**
     * Prikazuje dijalog korisniku je li siguran da želi napraviti promjenu.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     * @param product Proizvod koji se je mijenjao
     */

    private void checkSureChangeAlert(ActionEvent event, Product product) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Click yes if you want to change!",
                ButtonType.YES, ButtonType.NO);
        alert.showAndWait();

        if (alert.getResult() == ButtonType.YES) {
            productRepository.updateInDatabase(product);
            showSearchScreen(event);
        }
    }

    /**
     * Prikazuje korisniku dijalog o pogreškama ukoliko one postoje.
     * @param errors <Code>StringBuilder</Code> koji sadrži sve pogreške ukoliko one postoje.
     * @return Vraća se <Code>true</Code> ukoliko ima pogrešaka i <Code>false</Code> ukoliko nema.
     */

    private boolean showErrorsAlert(StringBuilder errors) {
        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Edit was unsuccessfull");
            alert.setContentText(errors.toString());
            alert.show();
            return true;
        }
        return false;
    }

    /**
     * Provjerava i briše objekt koji se mijenja ukoliko nema pogrešaka.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void removeProduct(ActionEvent event) {
        StringBuilder errorMessage = ErrorMessagesGenerator.generateProductRemoveErrors(product);
        product = product.findOutWhatTypeOfProduct();

        if (!errorMessage.isEmpty()) {
            ErrorMessagesGenerator.showRemoveError(errorMessage);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Click yes if you want to delete this product!",
                ButtonType.YES, ButtonType.NO);
        alert.showAndWait();

        if (alert.getResult() == ButtonType.YES) {
            productRepository.removeObjectFromDatabase(product);
            ChangeRecordLogger changeRecordLogger = new ChangeRecordLogger(
                    OBJECT_NAME, "Removed", product.getProductName(), "-",
                    UserSession.getInstance().getAccountType(), LocalDateTime.now());
            ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);
            showSearchScreen(event);
        }
    }

    /**
     * Mijenja tekst <Code>Label</Code>-a i čisti sadržaj  <Code>TextField</Code>-ova prema
     * odabranoj vrsti proizvoda.
     * */

    public void changeLabels() {
        ProductEditUtilis.changeLabels(firstTextField, secondTetField, productComboBox, firstLabel, secondLabel);
    }

    /**
     * Mijenja scenu ekrana na ekran u kojem se prikazuju svi postojeći proizvodi.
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
