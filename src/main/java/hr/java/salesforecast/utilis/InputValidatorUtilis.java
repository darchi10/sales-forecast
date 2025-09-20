package hr.java.salesforecast.utilis;

import org.slf4j.Logger;

import java.math.BigDecimal;

/**
 * Predstavlja metode koje validiraju unos korisnika
 */

public class InputValidatorUtilis {

    private InputValidatorUtilis () {}

    /**
     * Provjerava je li broj manji ili jednak nuli.
     * @param number Broj koji se provjerava
     * @return Vraća se true ako je broj nula ili manji
     * @param <T> Broj može biti bilo kojeg tipa koji nasljeđuje klasu <code>Number</code>
     */

    public static  <T extends Number> Boolean isNegativeNumberOrZero (T number) {
        return number.doubleValue() <= 0;
    }

    /**
     * Provjerava je li BigDecimal tip podataka dobro unešen ili je krivo unešen drugi tip.
     * @param textFieldNumberString TextField koji se provjerava
     * @param log Logira se iznimka ako se dogodi greška
     * @return vraća se true ako je dobro uneseno i false ako nije
     */

    public static Boolean validateBigDecimalNumber (String textFieldNumberString, Logger log) {
        BigDecimal number;
        try {
            number = new BigDecimal(textFieldNumberString);
        } catch (NumberFormatException e) {
            log.error(e.getMessage(), e);
            ErrorMessagesGenerator.generateWrongInputAlert();
            return false;
        }
        if (Boolean.TRUE.equals(InputValidatorUtilis.isNegativeNumberOrZero(number))) {
            ErrorMessagesGenerator.numberNotGreaterThanZeroAlert();
            return false;
        }
        return true;
    }

    /**
     * Provjerava je li Integer tip podataka dobro unešen ili je krivo unešen drugi tip.
     * @param textFieldNumberString TextField koji se provjerava
     * @param log Logira se iznimka ako se dogodi greška
     * @return vraća se true ako je dobro uneseno i false ako nije
     */

    public static Boolean validateIntegerNumber (String textFieldNumberString, Logger log) {
        Integer number;
        try {
            number = Integer.parseInt(textFieldNumberString);
        } catch (NumberFormatException e) {
            log.error(e.getMessage(), e);
            ErrorMessagesGenerator.generateWrongInputAlert();
            return false;
        }
        if (Boolean.TRUE.equals(InputValidatorUtilis.isNegativeNumberOrZero(number))) {
            ErrorMessagesGenerator.numberNotGreaterThanZeroAlert();
            return false;
        }
        return true;
    }

}
