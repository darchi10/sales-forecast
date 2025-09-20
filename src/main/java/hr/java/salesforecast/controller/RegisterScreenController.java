package hr.java.salesforecast.controller;

import hr.java.salesforecast.enums.AccountType;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.exception.NameAlreadyExistsException;
import hr.java.salesforecast.model.*;
import hr.java.salesforecast.repository.CompanyRepository;
import hr.java.salesforecast.repository.UserRepository;
import hr.java.salesforecast.repository.WorkUserRepository;
import hr.java.salesforecast.utilis.ScreenChangerUtilis;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Kontroler klasa za registraciju novih korisnika aplikacije.
 */

public class RegisterScreenController {
    private static final Logger log = LoggerFactory.getLogger(RegisterScreenController.class);
    private static final String LOGIN_FXML = "/hr/java/salesforecast/screens/loginScreen.fxml";
    @FXML
    public ComboBox<AccountType> accountTypeCombobox;
    @FXML
    public TextField usernameTextField;
    @FXML
    public TextField passwordTextField;
    @FXML
    public Label companyLabel;
    @FXML
    public GridPane registrationGridPane;

    private ComboBox<Company<Product>> companyComboBoxOutside;

    CompanyRepository<Company<Product>> companyRepository = new CompanyRepository<>();

    /**
     * Automatski se poziva nakon otvoranja FXML datoteke, služi da postavimo početne vrijednosti na ekran,
     * u ovom slučaju inicijaliziramo combobox.
     */

    public void initialize() {
        accountTypeCombobox.getItems().add(AccountType.BASIC_USER);
        accountTypeCombobox.getItems().add(AccountType.WORK_USER);
    }

    UserRepository<User> userRepository = new UserRepository<>();
    WorkUserRepository<WorkUser> workUserRepository = new WorkUserRepository<>();

    /**
     * Provjerava jesu li uneseni svi podatci i zadovoljavaju li uvjete, ako da stvori se novi korisnik.
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
     */

    public void registerUser(ActionEvent event) {
        String username = usernameTextField.getText();
        String password = passwordTextField.getText();
        AccountType accountType = accountTypeCombobox.getValue();

        StringBuilder sb = new StringBuilder();
        boolean allFilled;
        boolean usernameexists = true;
        try {
            usernameexists = User.usernameExistsCheck(username);
        } catch (NameAlreadyExistsException e) {
            log.info(e.getMessage(), e);
        }

        if (usernameexists) {
            sb.append("Username already exists.\n");
        }

        allFilled = checkIfAllFilled(sb, username, password, accountType);

        if (allFilled && !usernameexists) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Click yes if you want to create new account!",
                    ButtonType.YES, ButtonType.NO);
            alert.showAndWait();

            if (alert.getResult() == ButtonType.YES && accountType.equals(AccountType.BASIC_USER)) {
                User user = new User(username, password, accountType);
                userRepository.saveObjectToFile(user);
                userRepository.saveObjectToDatabase(user);
                generateSuccessAlert();

                try {
                    ScreenChangerUtilis.changeScreen(LOGIN_FXML, event);
                } catch (LoadingFXMLFileException e) {
                    log.error(e.getMessage(), e);
                }
            }
            else {
                Company<Product> company = companyComboBoxOutside.getValue();
                WorkUser workUser = new WorkUser(username, password, accountType, company);
                workUserRepository.saveObjectToFile(workUser);
                workUserRepository.saveObjectToDatabase(workUser);
                generateSuccessAlert();

                try {
                    ScreenChangerUtilis.changeScreen(LOGIN_FXML, event);
                } catch (LoadingFXMLFileException e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
        else {
            Alert alert1 = new Alert(Alert.AlertType.ERROR);
            alert1.setHeaderText("You haven't created a new account!");
            alert1.setContentText(sb.toString());
            alert1.showAndWait();
        }

    }

    /**
     * Provjerava jesu li uneseni svi podatci
     * @param sb Stingbuilder koji stvara poruku o grešci ako postoji.
     * @param username Provjerava je li unesen username
     * @param password Provjerava je li unesena loznika
     * @param accountType Provjerava je li odabrana vrsta korisničkog računa.
     * @return Vraća boolean je li sve uneseno
     */

    private boolean checkIfAllFilled(StringBuilder sb, String username, String password, AccountType accountType) {
        boolean allFilled = true;
        if (username.isEmpty()) {
            sb.append("Username cannot be empty! ");
            allFilled = false;
        }
        if (password.isEmpty()) {
            sb.append("Password cannot be empty! ");
            allFilled = false;
        }
        if (Optional.ofNullable(accountType).isEmpty()) {
            sb.append("Account type cannot be empty! ");
            allFilled = false;
        }
        if (Optional.ofNullable(accountType).isPresent() && accountType.equals(AccountType.WORK_USER) && Optional.ofNullable(companyComboBoxOutside).isEmpty()) {
            sb.append("Company cannot be empty!");
            allFilled = false;
        }
        return allFilled;
    }

    /**
     * Stvara dijalog koji korisniku obavještava da je korisnik uspješno stvoren.
     */

    private void generateSuccessAlert() {
        Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
        alert1.setHeaderText("Success");
        alert1.setContentText("You have successfully created a new account!");
        alert1.showAndWait();
    }

    /**
     * Osvježava <Code>companyComboBoxOutside</Code> jer kada odaberemo korisničku rolu workUser trebamo odabrati i
     * tvrtku za koju radi, dok običan user neterba. Znači dodaje ili uklanja combo box prema potrebi.
     */

    public void refreshCompanyComboBox() {
        companyLabel.setText("");
        registrationGridPane.getChildren().removeIf(node -> {
            Integer rowIndex;
            Integer colIndex;
            if (Optional.ofNullable(GridPane.getRowIndex(node)).isPresent() &&
                    Optional.ofNullable(GridPane.getColumnIndex(node)).isPresent()) {
                rowIndex = GridPane.getRowIndex(node);
                colIndex = GridPane.getColumnIndex(node);

                return rowIndex == 4 && colIndex == 1;
            }

            return false;
        });

        AccountType accountType = accountTypeCombobox.getValue();
        if (accountType.equals(AccountType.WORK_USER)) {
            companyLabel.setText("Please select company that you work for:");

            ComboBox<Company<Product>> companyComboBox = new ComboBox<>();
            companyComboBoxOutside = companyComboBox;
            List<Company<Product>> allCompanies = companyRepository.extractAllObjectsFromDatabase();
            companyComboBox.getItems().addAll(allCompanies);
            registrationGridPane.add(companyComboBox, 1, 4);
        }
    }

    /**
     * Vraća prikaz na ekran Login-a
     * @param event događaj koji se dogodi prilikom pritiska na gumb, pomoću njega se dobiva stage i mijenja scena.
     */

    public void backToLogin(ActionEvent event) {
        try {
            ScreenChangerUtilis.changeScreen(LOGIN_FXML, event);
        } catch (LoadingFXMLFileException e) {
            log.error(e.getMessage(), e);
        }
    }
}
