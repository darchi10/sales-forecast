package hr.java.salesforecast.controller.admin;

import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.utilis.ScreenChangerUtilis;
import hr.java.salesforecast.utilis.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Kontroler koji predstavlja "dashboard" za rolu "admin" pomoću kojeg klikom na razna gumba možemo
 * mijenjati ekrane prema tome čemu želimo pristupiti.
 */

public class AdminDashboardController {
    private static final Logger log = LoggerFactory.getLogger(AdminDashboardController.class);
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
     * Prikazuje ekran s podatcima o svim postojećim tvrtkama
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showCompanyScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/adminView/companiesScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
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
     * Prikazuje se ekran sa svim podatcima o proizvodima.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showProductScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/adminView/productsSearchScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Prikazuje ekran s podatcima o svim promjenama koje su se desile u aplikaciji.
     * @param event Događaj koji se dogodi prilikom pritiska npr. gumba, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showChangesScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/adminView/changesScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }

}
