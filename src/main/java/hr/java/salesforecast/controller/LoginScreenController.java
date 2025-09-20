package hr.java.salesforecast.controller;

import hr.java.salesforecast.enums.AccountType;
import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.User;
import hr.java.salesforecast.repository.UserRepository;
import hr.java.salesforecast.utilis.ScreenChangerUtilis;
import hr.java.salesforecast.utilis.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

/**
 * Kontroler klasa za login u aplikaciju, služi kako bi korisnika preusmjerio na pravi ekran prema njegovoj
 * korisničkoj roli.
 */

public class LoginScreenController {
    private static final Logger log = LoggerFactory.getLogger(LoginScreenController.class);
    @FXML
    public TextField usernameTextField;
    @FXML
    public PasswordField passwordTextField;

    /**
     * Prikazuje ekran za registraciju novih korisnika
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
     */

    public void showRegisterScreen(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/registerScreen.fxml", event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }

    UserRepository<User> userRepository = new UserRepository<>();

    /**
     * Provjerava unosene podatke te usmjerava korisnika na određeni ekran prema njegovoj roli.
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
     */

    public void login(ActionEvent event) {
        Properties props = new Properties();
        try(FileReader fileReader = new FileReader("database.properties")) {
            props.load(fileReader);
        } catch (IOException e) {
            log.error(MessagesEnum.PROPERTIES_FILE_LOAD_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.PROPERTIES_FILE_LOAD_EXCEPTION.getMessage(), e);
        }
        String adminPassword = props.getProperty("password");
        String adminUsername = props.getProperty("username");

        String username = usernameTextField.getText();
        String password = passwordTextField.getText();

        boolean wrongPasswordOrUsername = true;
        List<User> userList = userRepository.readFileObjects();
        for (User user : userList) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                wrongPasswordOrUsername = false;
                checkForUser(event, user);
            }
        }

        if (username.equals(adminPassword) && password.equals(adminUsername)) {
            wrongPasswordOrUsername = false;
            UserSession.setInstance(username, AccountType.ADMIN);
            try {
                ScreenChangerUtilis.changeScreen("/hr/java/salesforecast/screens/adminView/adminDashboard.fxml", event);
            } catch (LoadingFXMLFileException e) {
                log.error(e.getMessage(), e);
            }
        }

        if (wrongPasswordOrUsername) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login");
            alert.setHeaderText("Unsuccessfull login");
            alert.setContentText("You entered wrong username or password!\nIf u don't have an account please register!");
            alert.show();
        }
    }

    /**
     * Provjerava rolu korisničkog računa te ga prema toj roli usmjerava na određeni ekran
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
     * @param user korisnički račun kojemu provjeravamo korisničku rolu
     */

    private static void checkForUser(ActionEvent event, User user) {
        AccountType userAccountType = User.getAccountTypeFromUsername(user.getUsername()).orElse(AccountType.ADMIN);
        if (userAccountType.equals(AccountType.BASIC_USER)) {
            UserSession.setInstance(user.getUsername(), user.getRole());
            try {
                ScreenChangerUtilis.changeScreen(
                        "/hr/java/salesforecast/screens/basicUserView/basicUserDashboard.fxml", event);
            } catch (LoadingFXMLFileException e) {
                log.error(e.getMessage(), e);
            }

        }
        else {
            UserSession.setInstance(user.getUsername(), user.getRole());
            try {
                ScreenChangerUtilis.changeScreen(
                        "/hr/java/salesforecast/screens/workUserView/workUserDashboard.fxml", event);
            } catch (LoadingFXMLFileException e) {
                log.error(e.getMessage(), e);
            }
        }
    }

}