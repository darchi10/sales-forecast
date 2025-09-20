package hr.java.salesforecast.main;

import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.LoadingFXMLFileException;
import hr.java.salesforecast.threads.ChangeTableViewSaveThread;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Predstavlja početnu klasu projekta, u kojoj se pokreće početni javaFX
 */

public class SalesForecastApplication extends Application {
    private static Logger log = LoggerFactory.getLogger(SalesForecastApplication.class);

    /**
     * Poziva se nakon što se pokrene JavaFX aplikacija.
     * @param stage Primarna dio aplikacije koji služi da prikaziva scenu.
     * @throws LoadingFXMLFileException Baca se ukoliko dođe do greške prilikom učitavanja FXML datoteke.
     */

    @Override
    public void start(Stage stage) throws LoadingFXMLFileException {
        FXMLLoader fxmlLoader = new FXMLLoader
                (SalesForecastApplication.class.getResource("/hr/java/salesforecast/screens/loginScreen.fxml"));
        Scene scene;
        try {
            scene = new Scene(fxmlLoader.load(), 950, 650);
        } catch (IOException e) {
            log.error(MessagesEnum.FXML_LOAD_EXCEPTION.getMessage());
            throw new LoadingFXMLFileException(MessagesEnum.FXML_LOAD_EXCEPTION.getMessage(), e);
        }

        startChangesSaver();

        Image image = new Image(SalesForecastApplication.class.getResource(
                "/hr/java/salesforecast/img/logo.jpg").toExternalForm());
        stage.getIcons().add(image);
        stage.setTitle("Sales Forecast");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        log.info("Application started");
        launch();
    }

    /**
     * Započinje detekcija i spremanje svih promjena koje se dogode u aplikaciji.
     */

    public void startChangesSaver() {
        Timeline refreshTableViewTimeLine = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            ExecutorService executor = Executors.newFixedThreadPool(1);
            executor.execute(new ChangeTableViewSaveThread());
            executor.shutdown();
        }
        ),
                new KeyFrame(Duration.seconds(10))
        );
        refreshTableViewTimeLine.setCycleCount(Animation.INDEFINITE);
        refreshTableViewTimeLine.play();
    }
}