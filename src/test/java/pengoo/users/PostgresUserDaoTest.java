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

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

// Test PostgresUserDao nad docasnou PostgreSQL databazou v Dockeri (Testcontainers, https://java.testcontainers.org).
class PostgresUserDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static UserDao userDao;
    static long slovakId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        userDao = new PostgresUserDao(jdbcTemplate);
        // id slovenciny potrebujeme ako preferovany jazyk pouzivatela
        slovakId = jdbcTemplate.queryForObject("SELECT id FROM language WHERE code = 'sk'", Long.class);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    // pred kazdym testom vymazeme pouzivatelov, aby sa testy navzajom neovplyvnovali
    @BeforeEach
    void clearUsers() {
        jdbcTemplate.update("DELETE FROM users");
    }

    // pomocna metoda vytvori testovacieho pouzivatela (este neulozeneho)
    private User createUser(String username, String email) {
        return new User(null, username, email, "hash123", slovakId, false, LocalDateTime.now());
    }

    @Test
    void saveAssignsId() {
        // Arrange
        User user = createUser("maksym", "maksym@test.sk");

        // Act
        User saved = userDao.save(user);

        // Assert
        assertNotNull(saved.getId());
    }

    @Test
    void getByEmailFindsSavedUser() {
        // Arrange
        userDao.save(createUser("maksym", "maksym@test.sk"));

        // Act
        User found = userDao.getByEmail("maksym@test.sk");

        // Assert
        assertNotNull(found);
        assertEquals("maksym", found.getUsername());
        assertEquals(slovakId, found.getPreferredLanguageId());
    }

    @Test
    void getByEmailReturnsNullForUnknownEmail() {
        // Act
        User found = userDao.getByEmail("nikto@test.sk");

        // Assert
        assertNull(found);
    }

    @Test
    void getByIdFindsSavedUser() {
        // Arrange
        User saved = userDao.save(createUser("dmytro", "dmytro@test.sk"));

        // Act
        User found = userDao.getById(saved.getId());

        // Assert
        assertNotNull(found);
        assertEquals("dmytro@test.sk", found.getEmail());
    }

    @Test
    void updateChangesUsername() {
        // Arrange
        User saved = userDao.save(createUser("maksym", "maksym@test.sk"));
        saved.setUsername("maksis");

        // Act
        userDao.update(saved);

        // Assert
        User found = userDao.getById(saved.getId());
        assertEquals("maksis", found.getUsername());
    }
}