package hr.java.salesforecast.utilis;

import hr.java.salesforecast.recordlogger.ChangeRecordLogger;
import hr.java.salesforecast.recordlogger.ChangeRecordRepository;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * Sadrži pomoćne metode za kontroler klasu <code>ProductEditController</code>
 */

public class ProductEditUtilis {

    private ProductEditUtilis () {}

    /**
     * Dodaju se promjene na buffer niti koji te niti sprema
     * @param changeList Lista promjena koja su je dogodila
     */

    public static void addProductsChangesToThread(List<ChangeRecordLogger> changeList) {
        for (ChangeRecordLogger changeRecordLogger : changeList) {
            if (changeRecordLogger.hasData()) {
                ChangeRecordRepository.addChangeToBuffer(changeRecordLogger);
            }
        }
    }

    /**
     * Mijenja tekst <Code>Label</Code>-a i čisti sadržaj  <Code>TextField</Code>-ova prema
     * odabranoj vrsti proizvoda.
     * @param firstTextField Sadržaj textfielda se briše
     * @param secondTetField Sadržaj textfielda se briše
     * @param productComboBox Gleda se koja je vrsta proizvoda odabrana
     * @param firstLabel Label koji mijenja tekst prema odabranoj vrsti proizvoda
     * @param secondLabel Label koji mijenja tekst prema odabranoj vrsti proizvoda
     */

    public static void changeLabels(TextField firstTextField, TextField secondTetField, ComboBox<String> productComboBox,
                                    Label firstLabel, Label secondLabel) {
        firstTextField.clear();
        secondTetField.clear();
        if (productComboBox.getValue().equals("Clothing")) {
            firstLabel.setText("Enter color:");
            secondLabel.setText("Enter size:");
        }
        else if (productComboBox.getValue().equals("Electronic")) {
            firstLabel.setText("Enter how long does warranty last in months:");
            secondLabel.setText("Enter power usage (Watts per hour):");
        }
        else {
            firstLabel.setText("Enter material used:");
            secondLabel.setText("Enter weight:");
        }
    }
}


