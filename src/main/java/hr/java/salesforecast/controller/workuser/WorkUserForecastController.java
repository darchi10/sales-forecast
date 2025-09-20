package hr.java.salesforecast.controller.workuser;

import hr.java.salesforecast.model.Company;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.model.Sale;
import hr.java.salesforecast.model.WorkUser;
import hr.java.salesforecast.repository.SaleRepository;
import hr.java.salesforecast.repository.WorkUserRepository;
import hr.java.salesforecast.utilis.UserSession;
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
 * Kontroler koji predstavlja ekran za prikaz grafa o prodajama
 */

public class WorkUserForecastController {
    @FXML
    public BarChart<String, Number> barChart;
    @FXML
    public CategoryAxis xAxis;
    @FXML
    public NumberAxis yAxis;
    @FXML
    public ComboBox<Product> productCombBox;

    SaleRepository<Sale> saleRepository = new SaleRepository<>();
    WorkUserRepository<WorkUser> workUserRepository = new WorkUserRepository<>();
    Company<Product> userCompany = workUserRepository.
            extractCompanyFromWorkUserUsername(UserSession.getInstance().getUsername()).get();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        xAxis.setLabel("Day of the month");
        yAxis.setLabel("Number of Sales");

        List<Product> products = userCompany.getCompanyProducts();
        productCombBox.getItems().addAll(products);

        List<String> xCategories = new ArrayList<>();
        for (int i = 0; i <= 31; i++) {
            xCategories.add(String.valueOf(i));
        }
        xAxis.setCategories(FXCollections.observableArrayList(xCategories));
    }

    /**
     * Osvježava graf te obavještava korisnika ukoliko ima nekih problema.
     */

    public void refreshChart() {
        if (Optional.ofNullable(productCombBox.getValue()).isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Refresh chart");
            alert.setHeaderText("Error");
            alert.setContentText("You have to choose product!");
            alert.show();
            return;
        }

        barChart.setTitle("Alltime sales based on day of the month for product: " +
                productCombBox.getValue().getProductName());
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
     * Stvara mapu koja se popunjuje s podatcima za svaki dan u mjesecu i određenim brojem prodaja nekog proizvoda
     * na taj dan u mjesecu.
     * @param saleList Lista svih prodaja
     * @return Vraća se mapa (ključ: dan u mjesecu, iznos: broj prodaja proizvoda).
     */

    private Map<Integer, Integer> fillMapBasedOnDayOfSale(List<Sale> saleList) {
        Map<Integer, Integer> dayNumberOfSalesMap = new HashMap<>();
        for (Sale sale : saleList) {
            if (sale.getProduct().equals(productCombBox.getValue()) &&
                    sale.getCompany().equals(userCompany)) {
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
}
