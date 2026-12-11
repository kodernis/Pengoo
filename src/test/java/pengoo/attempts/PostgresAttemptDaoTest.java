package pengoo.attempts;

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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

// Test PostgresAttemptDao nad docasnou PostgreSQL databazou v Dockeri (Testcontainers, https://java.testcontainers.org).
class PostgresAttemptDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static AttemptDao attemptDao;
    static long userId;
    static long lessonId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        attemptDao = new PostgresAttemptDao(jdbcTemplate);

        // pokus potrebuje existujuceho pouzivatela a lekciu, vlozime ich priamo cez SQL
        userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (username, email, password_hash, preferred_language_id, created_at) "
                        + "VALUES ('test', 'test@test.sk', 'hash', (SELECT id FROM language WHERE code = 'sk'), now()) "
                        + "RETURNING id", Long.class);
        long topicId = jdbcTemplate.queryForObject(
                "INSERT INTO topic (name) VALUES ('Jedlo') RETURNING id", Long.class);
        lessonId = jdbcTemplate.queryForObject(
                "INSERT INTO lesson (topic_id, title, position) VALUES (?, 'Ovocie', 1) RETURNING id",
                Long.class, topicId);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    // pred kazdym testom vymazeme pokusy (najprv tabulky, ktore na ne odkazuju)
    @BeforeEach
    void clearAttempts() {
        jdbcTemplate.update("DELETE FROM attempt_answer");
        jdbcTemplate.update("DELETE FROM attempt_question");
        jdbcTemplate.update("DELETE FROM attempt");
    }

    // pomocna metoda - novy, este nedokonceny pokus
    private Attempt createAttempt() {
        return new Attempt(null, userId, lessonId, LocalDateTime.now(), null, null, 10);
    }

    @Test
    void saveAssignsId() {
        // Act
        Attempt saved = attemptDao.save(createAttempt());

        // Assert
        assertNotNull(saved.getId());
    }

    @Test
    void newAttemptIsNotFinished() {
        // Arrange
        Attempt saved = attemptDao.save(createAttempt());

        // Act
        Attempt found = attemptDao.getById(saved.getId());

        // Assert
        assertNull(found.getFinishedAt());
        assertNull(found.getScore());
    }

    @Test
    void updateSavesScore() {
        // Arrange
        Attempt saved = attemptDao.save(createAttempt());
        saved.setFinishedAt(LocalDateTime.now());
        saved.setScore(8);

        // Act
        attemptDao.update(saved);

        // Assert
        Attempt found = attemptDao.getById(saved.getId());
        assertEquals(8, found.getScore());
        assertNotNull(found.getFinishedAt());
    }

    @Test
    void getByUserIdReturnsAllUsersAttempts() {
        // Arrange
        attemptDao.save(createAttempt());
        attemptDao.save(createAttempt());

        // Act
        List<Attempt> attempts = attemptDao.getByUserId(userId);

        // Assert
        assertEquals(2, attempts.size());
    }

    @Test
    void getByIdReturnsNullForUnknownId() {
        // Act
        Attempt found = attemptDao.getById(999999);

        // Assert
        assertNull(found);
    }
}
