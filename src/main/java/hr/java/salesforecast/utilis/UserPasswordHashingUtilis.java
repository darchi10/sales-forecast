package hr.java.salesforecast.utilis;

/**
 * Predstavlja metoda pomoću kojih se mogu hashirati i de-hashirati lozinke
 */

public class UserPasswordHashingUtilis {

    private UserPasswordHashingUtilis(){}

    /**
     * Metoda kojom se hashira navedena lozinka
     * @param originalPassword Lozinka u originalnom stanju koju će se hashirati
     * @return Vraćamo hashiranu lozinku
     */

    public static String hashPassword(String originalPassword) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < originalPassword.length(); i++) {
            char character = originalPassword.charAt(i);
            if (i % 2 == 0) {
                sb.append((char)(character + 1));
            }
            else {
                sb.append((char)(character - 1));
            }
        }
        return sb.toString();
    }

    /**
     * Metoda koja hashiranu lozinku pretvara u originalnu.
     * @param hashedPassword Hashirana lozinka koja će se pretvoriti u originalnu
     * @return Vraća se originalna lozinka koji je korisnik unio
     */

    public static String extractPassword(String hashedPassword) {

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hashedPassword.length(); i++) {
            char character = hashedPassword.charAt(i);
            if (i % 2 == 0) {
                sb.append((char)(character - 1));
            }
            else {
                sb.append((char)(character + 1));
            }
        }

        return sb.toString();
    }

}
