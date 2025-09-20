package hr.java.salesforecast.utilis;

import hr.java.salesforecast.enums.AccountType;

/**
 * Predstavlja Singleton design pattern korisniče sesije koja sprema podatke o tome koji je user prijavljen u
 * aplikaciju.
 */

public final class UserSession {
    private static UserSession instance;

    private String username;
    private AccountType accountType;

    public UserSession(String username, AccountType accountType) {
        this.username = username;
        this.accountType = accountType;
    }

    /**
     * Metoda kojom mijenjamo trenutnu instancu korisničke sesije.
     * @param username Naziv user-a koji se nalazi u trenutnoj sesiji
     * @param accountType Vrsta (rola) usera koji se nalazi u trenutnoj sesiji
     */

    public static void setInstance(String username, AccountType accountType) {
        instance = new UserSession(username, accountType);
    }

    /**
     * Brišu se podatci s trenutne postavljene instance
     */

    public void cleanUserSession() {
        username = "";
        accountType = null;
    }

    public static UserSession getInstance() {
        return instance;
    }

    public String getUsername() {
        return username;
    }

    public AccountType getAccountType() {
        return accountType;
    }

}
