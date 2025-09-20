package hr.java.salesforecast.utilis;

import hr.java.salesforecast.model.*;
import hr.java.salesforecast.repository.CompanyRepository;
import hr.java.salesforecast.repository.SaleRepository;
import hr.java.salesforecast.repository.WorkUserRepository;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.List;

/**
 * Predstavlja skup metoda kojim generiramo dijalog o pogreškama ako one postoje
 */

public class ErrorMessagesGenerator {

    public static final String ERROR = "Error";

    private ErrorMessagesGenerator() {}

    /**
     * Provjerava da li je edit tvrtke validan (npr. da li su uneseni svi podatci..)
     * @param company Predstavlja tvrtku koju mijenjamo i za koju provjeravamo pogreške
     * @param name Naziv tvrtke koji provjeravamo
     * @param productsListView Proizvodi tvrtke koje provjeravamo
     * @param saleGoalListView Ciljevi prodaje za svaki proizvod koji provjeravamo
     * @return Vraća se stringbuilder koji sadrži pogreška ako ih ima
     */

    public static StringBuilder generateCompanyEditErrors(
            Company<Product> company, TextField name, ListView<Product> productsListView,
            ListView<Pair<Product, Integer>> saleGoalListView) {

        StringBuilder errorMessage = new StringBuilder();

        if (name.getText().isEmpty()) {
            errorMessage.append("You must enter a name!\n");
        }

        List<Product> productList = new ArrayList<>(productsListView.getItems());
        SaleRepository<Sale> saleRepository = new SaleRepository<>();

        List<Sale> sales = saleRepository.extractAllObjectsFromDatabase();
        for (Sale sale : sales) {
            if (sale.getCompany().getId().equals(company.getId()) && !productList.contains(sale.getProduct())) {
                errorMessage.append("You tried to remove some products that are used in Sale!\n");
            }
        }

        if (productList.isEmpty()) {
            errorMessage.append("You have to add atleast 1 product!\n");
        }

        if (saleGoalListView.getItems().isEmpty() || saleGoalListView.getItems().size() != productList.size()) {
            errorMessage.append("For every product you have to have 1 sale goal!\n");
        }

        return errorMessage;
    }

    /**
     * Provjerava da li se tvrtka koja se želi obrisati koristi u drugim djelovima aplikacija i prema tome se
     * stvara poruka o pogreškama ako je potrebno.
     * @param company Tvrtka za koju se provjerava može li se izbrisati
     * @return Vraća se stringbuilder koji sadrži tekst o pogreškama ako one postoje
     */

    public static StringBuilder generateCompanyEditRemovalErrors(Company<Product> company) {
        StringBuilder errorMessage = new StringBuilder();
        SaleRepository<Sale> saleRepository = new SaleRepository<>();
        WorkUserRepository<WorkUser> workUserRepository = new WorkUserRepository<>();

        List<Sale> sales = saleRepository.extractAllObjectsFromDatabase();
        for (Sale sale : sales) {
            if (sale.getCompany().getId().equals(company.getId())) {
                errorMessage.append("You tried to remove company that is used in Sale!\n");
            }
        }
        List<WorkUser> workUsers = workUserRepository.extractAllObjectsFromDatabase();
        for (WorkUser workUser : workUsers) {
            if (workUser.getCompany().getId().equals(company.getId())) {
                errorMessage.append("You tried to remove company that someone works for!\n");
            }
        }

        return errorMessage;
    }

    /**
     * Provjerava jesu li uneseni svi podatci za proizvod
     * @param nameTextField Provjerava se napisano ime
     * @param salePriceTextField Provjerava se napisana cijena prodaje
     * @param productionCostTextField Provjerava se napisana cijea proizvodnje
     * @param firstTextField Provjerava se određeni textfield
     * @param secondTetField Provjerava se određeni textfield
     * @return Vraća se stringbuilder koji sadrži tekst pogrešaka ako one postoje
     */

    public static StringBuilder checkForAllProductData(TextField nameTextField, TextField salePriceTextField,
                                                       TextField productionCostTextField, TextField firstTextField,
                                                       TextField secondTetField) {

        StringBuilder errorMessage = new StringBuilder();
        if (nameTextField.getText().isEmpty()) {
            errorMessage.append("You must enter a name!\n");
        }
        if (salePriceTextField.getText().isEmpty()) {
            errorMessage.append("You must enter a sale price!\n");
        }
        if (productionCostTextField.getText().isEmpty()) {
            errorMessage.append("You must enter a production cost!\n");
        }
        if (firstTextField.getText().isEmpty()) {
            errorMessage.append("You must enter all text fields!\n");
        }
        if (secondTetField.getText().isEmpty()) {
            errorMessage.append("You must enter all text fields!\n");
        }

        return errorMessage;
    }

    /**
     * Provjerava da li se proizvod koji se želi obrisati koristi u drugim djelovima aplikacija i prema tome se
     * stvara poruka o pogreškama ako je potrebno.
     * @param product Proizvod za koji se provjerava može li se izbrisati
     * @return Vraća se stringbuilder koji sadrži tekst o pogreškama ako one postoje
     */

    public static StringBuilder generateProductRemoveErrors(Product product) {
        StringBuilder errorMessage = new StringBuilder();

        SaleRepository<Sale> saleRepository = new SaleRepository<>();
        CompanyRepository<Company<Product>> companyRepository = new CompanyRepository<>();

        List<Sale> sales = saleRepository.extractAllObjectsFromDatabase();
        for (Sale sale : sales) {
            if (sale.getProduct().getId().equals(product.getId())) {
                errorMessage.append("You tried to remove product that is used in Sale!\n");
            }
        }
        List<Company<Product>> companies = companyRepository.extractAllObjectsFromDatabase();
        for (Company<Product> company : companies) {
            if (company.getCompanyProducts().contains(product)) {
                errorMessage.append("You tried to remove product that is used in Company!\n");
            }
        }

        return errorMessage;
    }

    /**
     * Provjerava je li edit prodaje validan
     * @param quantity Gleda se je li količina unesena
     * @return Vraća se stringbuilder s tekstom o pogreškama ako one postoje
     */

    public static StringBuilder generateSaleEditErrors(TextField quantity) {
        StringBuilder errors = new StringBuilder();
        if (quantity.getText().isEmpty()) {
            errors.append("You must enter a quantity!\n");
        }
        return errors;
    }

    /**
     * Generira dijalog o pogrešci korisnika prilikom unosa, unešen krivi tim podataka (potreban broj unesena slova..)
     */

    public static void generateWrongInputAlert() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Sales Forecast");
        alert.setHeaderText(ERROR);
        alert.setContentText("Please enter a number where are you asked to!");
        alert.show();
    }

    /**
     * Generira dijalog o pogrešci korisnika ako unese broj manji ili jednako 0, a potreban je pozitivan broj.
     */

    public static void numberNotGreaterThanZeroAlert() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Sales Forecast");
        alert.setHeaderText(ERROR);
        alert.setContentText("All numbers must be greater than zero!");
        alert.show();
    }

    /**
     * Generira dijalog o pogrešci kod pokušaja brisanja objekta koji se koristi negdje u aplikaciji.
     * @param error Poruka koja će se ispisivati korisniku
     */

    public static void showRemoveError(StringBuilder error) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(ERROR);
        alert.setHeaderText("Unsuccessful attempt to remove!");
        alert.setContentText(error.toString());
        alert.show();
    }

}
