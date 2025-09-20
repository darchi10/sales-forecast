package hr.java.salesforecast.controller.basicuser;

import hr.java.salesforecast.model.Company;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.model.Sale;
import hr.java.salesforecast.repository.CompanyRepository;
import hr.java.salesforecast.repository.SaleRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;

import java.util.*;

/**
 * Predstavlja kontroler za ekran na kojem se nalazi graf o prodajama.
 */

public class BasicUserForecastController {
    @FXML
    public BarChart<String, Number> barChart;
    @FXML
    public CategoryAxis xAxis;
    @FXML
    public NumberAxis yAxis;
    @FXML
    public ComboBox<Product> productCombBox;
    @FXML
    public ComboBox<Company<Product>> companyComboBox;

    SaleRepository<Sale> saleRepository = new SaleRepository<>();
    CompanyRepository<Company<Product>> companyRepository = new CompanyRepository<>();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo graf i combobox.
     */

    public void initialize() {
        xAxis.setLabel("Day of the month");
        yAxis.setLabel("Number of Sales");

        List<Company<Product>> companies = companyRepository.extractAllObjectsFromDatabase();
        companyComboBox.getItems().addAll(companies);

        List<String> xCategories = new ArrayList<>();
        for (int i = 1; i <= 31; i++) {
            xCategories.add(String.valueOf(i));
        }
        xAxis.setCategories(FXCollections.observableArrayList(xCategories));
    }

    /**
     * Osvježavamo podatke na grafu prema odabranim vrijednostima iz combobox-eva.
     */

    public void refreshChart() {
        if (Optional.ofNullable(productCombBox.getValue()).isEmpty() ||
                Optional.ofNullable(companyComboBox.getValue()).isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Refresh chart");
            alert.setHeaderText("Error");
            alert.setContentText("You have to choose all combo boxes!");
            alert.show();
            return;
        }

        barChart.setTitle("Alltime sales based on day of the month for product: " +
                productCombBox.getValue().getProductName() + ", Company: " + companyComboBox.getValue().getCompanyName());
        List<Sale> saleList = saleRepository.extractAllObjectsFromDatabase();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Sales");

        Map<Integer, Integer> dayNumberOfSalesMap = fillMapBasedOnDayOfSale(saleList);

        for (Map.Entry<Integer, Integer> entry : dayNumberOfSalesMap.entrySet()) {
            series.getData().add(new XYChart.Data<>(String.valueOf(entry.getKey()), entry.getValue()));
        }

        barChart.getData().clear();
        barChart.getData().add(series);
    }

    /**
     * Stvara se mapa po danima, svakom danu je pridružena brojka o količini prodaje u tom danu.
     * @param saleList Lista svih prodaja koje su se dogodile
     * @return Vraća mapu po danima i količini prodaja za taj dan.
     */

    private Map<Integer, Integer> fillMapBasedOnDayOfSale(List<Sale> saleList) {
        Map<Integer, Integer> dayNumberOfSalesMap = new HashMap<>();
        for (Sale sale : saleList) {
            if (sale.getProduct().equals(productCombBox.getValue()) &&
                    sale.getCompany().equals(companyComboBox.getValue())) {
                Integer day = sale.getDateOfSale().getDayOfMonth();
                Integer quantity = sale.getQuantity();
                if (dayNumberOfSalesMap.containsKey(day)) {
                    dayNumberOfSalesMap.put(day, dayNumberOfSalesMap.get(day) + quantity);
                }
                else {
                    dayNumberOfSalesMap.put(day, quantity);
                }
            }
        }
        return dayNumberOfSalesMap;
    }

    /**
     * Osvježava proizvode koji se mogu odabrati prema odabranoj tvrtci.
     */

    public void refreshProductComboBox() {
        productCombBox.getItems().clear();
        productCombBox.getItems().addAll(companyComboBox.getValue().getCompanyProducts());
    }
}
