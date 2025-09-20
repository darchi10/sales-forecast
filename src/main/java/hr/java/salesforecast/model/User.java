package hr.java.salesforecast.model;

import hr.java.salesforecast.enums.AccountType;
import hr.java.salesforecast.exception.NameAlreadyExistsException;
import hr.java.salesforecast.repository.UserRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Predstavlja korisnika aplikacije koji prema svojoj roli ima određene mogućnosti.
 */

public class User extends Entity{
    private String username;
    private String password;
    private AccountType role;

    public User(Long id, String username, String password, AccountType role) {
        super(id);
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public User(String username, String password, AccountType role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public AccountType getRole() {
        return role;
    }

    public void setRole(AccountType role) {
        this.role = role;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        User user = (User) o;
        return Objects.equals(username, user.username) && Objects.equals(password, user.password) && role == user.role;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), username, password, role);
    }

    /**
     * Provjerava da li navedeni username već postoji, jer svaki korisnik mora imati jedinstven username.
     * @param username Username koji se provjerava
     * @return Vraća se boolean true ili false
     * @throws NameAlreadyExistsException Ako ime već postoji baca se navedena iznimka
     */

    public static boolean usernameExistsCheck(String username) throws NameAlreadyExistsException {
        UserRepository<User> userRepository = new UserRepository<>();
        List<User> allUsers = userRepository.extractAllObjectsFromDatabase();

        for (User user : allUsers) {
            if (user.getUsername().equals(username)) {
                throw new NameAlreadyExistsException("Someone has already got account with username:" + username);
            }
        }

        return false;
    }

    /**
     * Vraća rolu koju korisnik ima prema njegovom username-u.
     * @param username Username za koji se traži rola
     * @return Vraća se <code>AccountType</code> (rola) koju korisnik ima.
     */

    public static Optional<AccountType> getAccountTypeFromUsername(String username) {
        UserRepository<User> userRepository = new UserRepository<>();
        List<User> allUsers = userRepository.extractAllObjectsFromDatabase();

        for (User user : allUsers) {
            if (user.getUsername().equals(username)) {
                return Optional.ofNullable(user.getRole());
            }
        }
        return Optional.empty();
    }

}
