package hr.java.salesforecast.controller.workuser;

import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.utilis.ScreenChangerUtilis;
import hr.java.salesforecast.utilis.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Kontroler koji predstavlja "dashboard" za rolu "Work User" pomoću kojeg klikom na razna gumba možemo
 * mijenjati ekrane prema tome čemu želimo pristupiti.
 */

public class WorkUserDashboardController {
    private static final Logger log = LoggerFactory.getLogger(WorkUserDashboardController.class);
    @FXML
    public Label usernameLabel;

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo label da ispisuje određeni tekst.
     */

    public void initialize() {
        usernameLabel.setText("Welcome, " + UserSession.getInstance().getUsername());
    }

    /**
     * Vraća nas na login ekran kada se odjavljujemo.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showLoginScreen(ActionEvent event) {
        UserSession.getInstance().cleanUserSession();
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/loginScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Mijenja ekran na ekran koji prikazuje podatke o svim obavljenim prodajama.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showSalesScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/workUserView/workUserSaleScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Mijenja ekran na ekran koji prikazuje graf s podatcima o pradajama
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showForecastScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/workUserView/workUserForecastScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Mijenja ekran na ekran koji prikazuje neke
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showReportScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/workUserView/workUserReportScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }
}
