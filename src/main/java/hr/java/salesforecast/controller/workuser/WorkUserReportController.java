package hr.java.salesforecast.controller.workuser;

import hr.java.salesforecast.model.Company;
import hr.java.salesforecast.model.Product;
import hr.java.salesforecast.model.WorkUser;
import hr.java.salesforecast.repository.WorkUserRepository;
import hr.java.salesforecast.utilis.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.util.Pair;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;

/**
 * Kontroler koji predstavlja ekran za niz statističkih podatako o ostvarenim rezultatima tvrtke.
 */

public class WorkUserReportController {
    @FXML
    public Label titleText;
    @FXML
    public Label allTimeProft;
    @FXML
    public Label reachedSaleGoalsLabel;
    @FXML
    public Label failedSaleGoalsLabel;
    @FXML
    public ListView<Pair<Product, Integer>> productsNumberOfSaleListView;
    @FXML
    public ListView<Pair<Product, Integer>> companySaleGoals;

    WorkUserRepository<WorkUser> workUserRepository = new WorkUserRepository<>();
    Company<Product> workUserCompany = workUserRepository.extractCompanyFromWorkUserUsername(
            UserSession.getInstance().getUsername()).get();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {

        titleText.setText("Here you can see some statistics for the company: " + workUserCompany.getCompanyName());

        BigDecimal profit = workUserCompany.calculateAllTimeProfit();
        DecimalFormat numberFormat = new DecimalFormat("#,###.00");

        String formatedNumber = numberFormat.format(profit);

        if (profit.compareTo(BigDecimal.ZERO) > 0) {
            allTimeProft.setStyle("-fx-text-fill: green;");
            allTimeProft.setText(formatedNumber + "$");
        }
        else if (profit.compareTo(BigDecimal.ZERO) < 0) {
            allTimeProft.setStyle("-fx-text-fill: red;");
            allTimeProft.setText(formatedNumber + "$");
        }

        Integer numberOfReachedSaleGoals = workUserCompany.getNumberOfReachedSaleGoals();
        Integer numberOfFailedSaleGoals = workUserCompany.getNumberOfFailedSaleGoals();

        failedSaleGoalsLabel.setStyle("-fx-text-fill: red;");
        failedSaleGoalsLabel.setText(String.valueOf(numberOfFailedSaleGoals));

        reachedSaleGoalsLabel.setStyle("-fx-text-fill: green;");
        reachedSaleGoalsLabel.setText(String.valueOf(numberOfReachedSaleGoals));

        Map<Product, Integer> productIntegerMap = workUserCompany.calculateSalesPerProduct();
        List<Pair<Product, Integer>> productIntegerPairList = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : productIntegerMap.entrySet()) {
            productIntegerPairList.add(new Pair<>(entry.getKey(), entry.getValue()));
        }

        productsNumberOfSaleListView.getItems().addAll(productIntegerPairList);
        Map<Product, Integer> companySaleGoalsMap = workUserCompany.getSaleGoal().getNumberOfExcpectedSalesPerProduct();
        List<Pair<Product, Integer>> saleGoalPairList = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : companySaleGoalsMap.entrySet()) {
            saleGoalPairList.add(new Pair<>(entry.getKey(), entry.getValue()));
        }
        companySaleGoals.getItems().addAll(saleGoalPairList);
    }
}
