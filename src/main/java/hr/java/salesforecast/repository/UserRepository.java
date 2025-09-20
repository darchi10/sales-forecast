package hr.java.salesforecast.repository;

import hr.java.salesforecast.enums.AccountType;
import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.EmptyRepositoryResultException;
import hr.java.salesforecast.exception.FileAccessException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.User;
import hr.java.salesforecast.utilis.UserPasswordHashingUtilis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Repozitorij s raznim metodama za upravljanje objektima <Code>User</Code> u bazi podataka.
 * @param <T> Tip podataka mora nasljeđivati klasu <Code>User</Code>.
 */

public class UserRepository <T extends User> implements FileRepositoryMethods<T>, DatabaseRepositoryMethods<T> {
    private static final String USERS_FILE_PATH = "loginInfo/users.txt";
    private static final Integer NUMBER_OF_ROWS_PER_USER = 2;
    private static final Logger log = LoggerFactory.getLogger(UserRepository.class);

    @Override
    public List<T> readFileObjects() {
        List<T> users = new ArrayList<>();

        try(Stream<String> stream = Files.lines(Path.of(USERS_FILE_PATH))) {
            List<String> fileRows = stream.toList();

            for (int recoredNumber = 0; recoredNumber < (fileRows.size() / NUMBER_OF_ROWS_PER_USER); recoredNumber++) {
                String username = fileRows.get(recoredNumber * NUMBER_OF_ROWS_PER_USER);
                String hashedPassword = fileRows.get(recoredNumber * NUMBER_OF_ROWS_PER_USER + 1);

                String originalPassoword = UserPasswordHashingUtilis.extractPassword(hashedPassword);
                AccountType accountType = getAccountTypeFromUsername(username).orElse(null);

                User user = new User(username, originalPassoword, accountType);
                users.add((T) user);
            }

        } catch (IOException e) {
            log.error(MessagesEnum.FILE_LOAD_EXCEPTION.getMessage());
            throw new FileAccessException(MessagesEnum.FILE_LOAD_EXCEPTION.getMessage(), e);
        }

        return users;
    }

    /**
     * Sprema listu korisnika u datoteku.
     * @param users Lista korisnika koja se sprema u datoteku.
     */

    private void saveObjectsToFile(List<T> users) {
        try(PrintWriter printWriter = new PrintWriter(USERS_FILE_PATH)) {
            for (T user : users) {
                printWriter.println(user.getUsername());
                String hashedPassword = UserPasswordHashingUtilis.hashPassword(user.getPassword());
                printWriter.println(hashedPassword);
            }
            printWriter.flush();
        } catch (FileNotFoundException e) {
            log.error(MessagesEnum.FILE_NOT_FOUND_EXCEPTION.getMessage());
            throw new FileAccessException(MessagesEnum.FILE_NOT_FOUND_EXCEPTION.getMessage(), e);
        }

    }

    @Override
    public void saveObjectToFile(T user) {
        List<T> users = readFileObjects();
        users.add(user);
        saveObjectsToFile(users);
    }

    Database database = new Database();

    @Override
    public T findById(Long id) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT ID, USERNAME, ROLE, HASHED_PASSWORD FROM USERS WHERE ID = ?");
            stmt.setLong(1, id);

            ResultSet resultSet = stmt.executeQuery();

            if (resultSet.next()) {
                User user = extractUserFromDatabase(resultSet);
                stmt.close();
                return (T) user;
            }
            else {
                stmt.close();
                String error = "User with id " + id + " not found";
                log.error(error);
                throw new EmptyRepositoryResultException(error);
            }
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    @Override
    public List<T> extractAllObjectsFromDatabase() {
        List<T> userList = new ArrayList<>();

        try(Connection connection = database.connectToDatabase()) {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(
                    "SELECT ID, USERNAME, ROLE, HASHED_PASSWORD FROM USERS");

            while (resultSet.next()) {
                User user = extractUserFromDatabase(resultSet);
                userList.add((T) user);
            }
            statement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
        return userList;
    }

    /**
     * Izvlači podatke o korisniku iz rezultata upita baze podataka(<Code>ResultSet</Code>).
     * @param resultSet Set rezultata koji su dobiveni upitom baze podataka.
     * @return Vraća se korisnik stvoren na temelju dobivenih podataka.
     * @throws SQLException Ako dođe do greške prilikom izvršavanja SQL upita ili pristupa podacima iz baze.
     */

    private static User extractUserFromDatabase(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("ID");
        String username = resultSet.getString("USERNAME");
        AccountType accountType = AccountType.valueOf(resultSet.getString("ROLE"));
        String hashedPassword = resultSet.getString("HASHED_PASSWORD");
        String password = UserPasswordHashingUtilis.extractPassword(hashedPassword);
        return new User(id, username, password, accountType);
    }

    @Override
    public void saveObjectToDatabase(T user) {
        try(Connection connection = database.connectToDatabase()) {

            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO USERS(USERNAME, ROLE, HASHED_PASSWORD) VALUES(?, ?, ?)");

            preparedStatement.setString(1, user.getUsername());
            preparedStatement.setString(2, user.getRole().toString());
            preparedStatement.setString(3, UserPasswordHashingUtilis.hashPassword(user.getPassword()));
            preparedStatement.executeUpdate();

            preparedStatement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Dobiva se tip korisničkog računa (rola) na temelju korisnikovog <Code>username</Code>-a.
     * @param username Na temelju ovoga se traži i dobija tip korisničkog računa.
     * @return Vraća se vrsta/tip korisničkog računa.
     */

    public Optional<AccountType> getAccountTypeFromUsername(String username) {
        try (Connection connection = database.connectToDatabase()) {
            PreparedStatement stmt = connection.prepareStatement(
                    "SELECT ROLE FROM USERS WHERE USERNAME = ?");
            stmt.setString(1, username);
            ResultSet resultSet = stmt.executeQuery();
            if (resultSet.next()) {
                AccountType accountType = AccountType.valueOf(resultSet.getString("ROLE"));
                stmt.close();
                return Optional.of(accountType);
            }
            stmt.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
        return Optional.empty();
    }

}
