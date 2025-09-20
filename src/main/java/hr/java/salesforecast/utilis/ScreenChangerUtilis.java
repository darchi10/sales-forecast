package hr.java.salesforecast.utilis;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.main.SalesForecastApplication;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Sadrži metodu pomoću koje jednostavnije mijenjamo scene, tj. ekrane koje se žele prikazati.
 */

public class ScreenChangerUtilis {

    private ScreenChangerUtilis() {}

    /**
     * Mijenja scenu trenutnog stage-a
     * @param fxml Lokacija fxml datoteke koje želimo prikazati kao sljedeću scenu.
     * @param event Događaj preko kojeg možemo pristupiti trenutnom stage-u i promjeniti mu scenu.
     * @throws LoadingFXMLFileException Baca iznimku ako se dogodi određena pogreška kod fxml datoteke.
     */

    public static void changeScreen(String fxml, ActionEvent event) throws LoadingFXMLFileException {
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();

        FXMLLoader fxmlLoader = new FXMLLoader
                (SalesForecastApplication.class.getResource(fxml));

        Scene scene;
        try {
            scene = new Scene(fxmlLoader.load(), 950, 650);
        } catch (IOException e) {
            throw new LoadingFXMLFileException(MessagesEnum.FXML_LOAD_EXCEPTION.getMessage(), e);
        }
        stage.setScene(scene);
        stage.show();
    }

}
