package pengoo.users;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;
import pengoo.Factory;
import pengoo.languages.Language;
import pengoo.languages.PostgresLanguageDao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test biznis logiky UserService (registracia, prihlasenie, sprava pouzivatelov adminom)
// nad docasnou PostgreSQL databazou (Testcontainers, https://java.testcontainers.org).
class UserServiceTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static UserService userService;
    static Language slovak;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        userService = new UserService(new PostgresUserDao(jdbcTemplate));
        slovak = new PostgresLanguageDao(jdbcTemplate).getByCode("sk");
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    @BeforeEach
    void clearUsers() {
        jdbcTemplate.update("DELETE FROM users");
    }

    @Test
    void registerStoresHashNotPassword() {
        // Act
        User user = userService.register("maksym", "maksym@test.sk", "heslo123", "heslo123", slovak);

        // Assert - v databaze je BCrypt hash, nie povodne heslo
        assertNotEquals("heslo123", user.getPasswordHash());
        assertTrue(user.getPasswordHash().startsWith("$2a$"));
    }

    @Test
    void registerRejectsDifferentPasswords() {
        // Act
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                userService.register("maksym", "maksym@test.sk", "heslo123", "ine-heslo", slovak));

        // Assert - sprava je kluc prekladu
        assertEquals("validation.passwordMismatch", e.getMessage());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        // Arrange
        userService.register("maksym", "maksym@test.sk", "heslo123", "heslo123", slovak);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () ->
                userService.register("iny", "maksym@test.sk", "heslo123", "heslo123", slovak));
    }

    @Test
    void loginWithWrongPasswordFails() {
        // Arrange
        userService.register("maksym", "maksym@test.sk", "heslo123", "heslo123", slovak);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> userService.login("maksym@test.sk", "zle-heslo"));
    }

    @Test
    void createUserCanCreateAdmin() {
        // Act
        userService.createUser("admin", "admin@test.sk", "heslo123", slovak, true);

        // Assert
        assertTrue(userService.login("admin@test.sk", "heslo123").isAdmin());
    }

    @Test
    void updateUserWithEmptyPasswordKeepsOldPassword() {
        // Arrange
        User admin = userService.createUser("admin", "admin@test.sk", "heslo123", slovak, true);
        User user = userService.createUser("maksym", "maksym@test.sk", "heslo123", slovak, false);

        // Act - admin zmeni meno, heslo necha prazdne
        userService.updateUser(user, "maksis", "maksym@test.sk", "", slovak, false, admin);

        // Assert - stare heslo stale plati
        assertEquals("maksis", userService.login("maksym@test.sk", "heslo123").getUsername());
    }

    @Test
    void adminCannotRemoveOwnAdminRights() {
        // Arrange
        User admin = userService.createUser("admin", "admin@test.sk", "heslo123", slovak, true);

        // Act + Assert
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                userService.updateUser(admin, "admin", "admin@test.sk", "", slovak, false, admin));
        assertEquals("admin.error.ownAdmin", e.getMessage());
    }

    @Test
    void adminCannotDeleteHimself() {
        // Arrange
        User admin = userService.createUser("admin", "admin@test.sk", "heslo123", slovak, true);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(admin, admin));
    }
}
