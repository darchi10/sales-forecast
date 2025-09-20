package hr.java.salesforecast.controller.basicuser;

import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.utilis.ScreenChangerUtilis;
import hr.java.salesforecast.utilis.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Kontroler koji predstavlja "dashboard" za rolu "Basic user" pomoću kojeg klikom na razna gumba možemo
 * mijenjati ekrane prema tome čemu želimo pristupiti.
 */

public class BasicUserDashboardController {
    private static final Logger log = LoggerFactory.getLogger(BasicUserDashboardController.class);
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
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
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
     * Prikazuje ekran sa svim podatcima o prodajama.
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showSaleScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/basicUserView/basicUserSaleScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * Prikazuje ekran za dodatne podatke o svim prodajama.
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showForecastScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/basicUserView/basicUserForecastScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }
}
