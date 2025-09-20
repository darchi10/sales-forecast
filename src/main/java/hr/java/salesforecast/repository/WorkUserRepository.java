package hr.java.salesforecast.repository;

import hr.java.salesforecast.enums.AccountType;
import hr.java.salesforecast.enums.MessagesEnum;
import hr.java.salesforecast.exception.FileAccessException;
import hr.java.salesforecast.exception.RepositoryAccessException;
import hr.java.salesforecast.model.*;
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
 * Repozitorij s raznim metodama za upravljanje objektima <Code>WorkUser</Code> u bazi podataka.
 * @param <T> Tip podataka mora nasljeđivati klasu <Code>WorkUser</Code>.
 */

public class WorkUserRepository<T extends WorkUser> implements FileRepositoryMethods<T> {
    private static final String USERS_FILE_PATH = "loginInfo/users.txt";
    private static final Integer NUMBER_OF_ROWS_PER_USER = 2;
    private static final Logger log = LoggerFactory.getLogger(WorkUserRepository.class);

    @Override
    public List<T> readFileObjects() {
        List<T> users = new ArrayList<>();

        try(Stream<String> stream = Files.lines(Path.of(USERS_FILE_PATH))) {
            List<String> fileRows = stream.toList();

            for (int recoredNumber = 0; recoredNumber < (fileRows.size() / NUMBER_OF_ROWS_PER_USER); recoredNumber++) {
                String username = fileRows.get(recoredNumber * NUMBER_OF_ROWS_PER_USER);
                String hashedPassword = fileRows.get(recoredNumber * NUMBER_OF_ROWS_PER_USER + 1);

                String originalPassoword = UserPasswordHashingUtilis.extractPassword(hashedPassword);
                WorkUser workUser = new WorkUser(username, originalPassoword, AccountType.WORK_USER);
                users.add((T) workUser);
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
    UserRepository<User> userRepository = new UserRepository<>();
    CompanyRepository<Company<Product>> companyRepository = new CompanyRepository<>();

    /**
     * Dohvaća sve objekte iz baze podataka.
     * @return Vraća pronađene objekte.
     */

    public List<T> extractAllObjectsFromDatabase() {
        List<T> workUsers = new ArrayList<>();

        try (Connection connection = database.connectToDatabase()) {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT USERS_ID, COMPANY_ID FROM WORK_USERS");

            while (resultSet.next()) {
                WorkUser workUser = extractWorkUserFromDatabase(resultSet);
                workUsers.add((T) workUser);
            }
            statement.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
        return workUsers;
    }

    /**
     * Izvlači podatke o poslovnom korisniku iz rezultata upita baze podataka(<Code>ResultSet</Code>).
     * @param resultSet Set rezultata koji su dobiveni upitom baze podataka.
     * @return Vraća se poslovni korisnik stvoren na temelju dobivenih podataka.
     * @throws SQLException Ako dođe do greške prilikom izvršavanja SQL upita ili pristupa podacima iz baze.
     */

    private WorkUser extractWorkUserFromDatabase(ResultSet resultSet) throws SQLException {
        Long userId = resultSet.getLong("USERS_ID");
        Long companyId = resultSet.getLong("COMPANY_ID");
        User user = userRepository.findById(userId);
        Company<Product> company = companyRepository.findById(companyId);
        return new WorkUser(user.getId(), user.getUsername(), user.getPassword(), user.getRole(), company);
    }

    /**
     * Sprema poslovnog korisnika na bazu podataka.
     * @param workUser Korisnik koji se sprema.
     */

    public void saveObjectToDatabase(T workUser) {
        try(Connection connection = database.connectToDatabase()) {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO USERS(USERNAME, ROLE, HASHED_PASSWORD) VALUES(?,?,?)");

            preparedStatement.setString(1, workUser.getUsername());
            preparedStatement.setString(2, workUser.getRole().toString());
            preparedStatement.setString(3, UserPasswordHashingUtilis.hashPassword(workUser.getPassword()));
            preparedStatement.executeUpdate();

            preparedStatement.close();
            PreparedStatement preparedStatement2 = connection.prepareStatement(
                    "INSERT INTO WORK_USERS(USERS_ID, COMPANY_ID) VALUES(?,?)");

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(
                    "SELECT ID FROM USERS WHERE ID=(SELECT max(id) FROM USERS);");

            if (resultSet.next()) {
                preparedStatement2.setLong(1, resultSet.getLong("id"));
                preparedStatement2.setLong(2, workUser.getCompany().getId());
                preparedStatement2.executeUpdate();
            }
            statement.close();
            preparedStatement2.close();
        } catch (SQLException | IOException e) {
            log.error(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage());
            throw new RepositoryAccessException(MessagesEnum.DATABASE_ACCESS_EXCEPTION.getMessage(), e);
        }
    }

    /**
     * Pronalazi se tvrtke za koju radi poslovni korisnik na temelju njegovo <Code>Username</Code>-a.
     * @param username <Code>Username</Code> na temelju kojeg se traži tvrtka.
     * @return Vraća se pronađena tvrtka za koju poslovni korisnik radi.
     */

    public Optional<Company<Product>> extractCompanyFromWorkUserUsername(String username) {
        List<T> workUsers = extractAllObjectsFromDatabase();
        for (WorkUser workUser : workUsers) {
            if (workUser.getUsername().equals(username)) {
                return Optional.ofNullable(workUser.getCompany());
            }
        }
        return Optional.empty();
    }
}
