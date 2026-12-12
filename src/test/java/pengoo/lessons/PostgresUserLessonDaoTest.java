package pengoo.lessons;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;
import pengoo.Factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test PostgresUserLessonDao (ktore lekcie ma pouzivatel prestudovane)
// nad docasnou PostgreSQL databazou v Dockeri (Testcontainers, https://java.testcontainers.org).
class PostgresUserLessonDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static UserLessonDao userLessonDao;
    static long userId;
    static long fruitLessonId;
    static long vegetableLessonId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        userLessonDao = new PostgresUserLessonDao(jdbcTemplate);

        userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (username, email, password_hash, preferred_language_id, created_at) "
                        + "VALUES ('test', 'test@test.sk', 'hash', (SELECT id FROM language WHERE code = 'sk'), now()) "
                        + "RETURNING id", Long.class);
        long topicId = jdbcTemplate.queryForObject(
                "INSERT INTO topic (name) VALUES ('Jedlo') RETURNING id", Long.class);
        fruitLessonId = jdbcTemplate.queryForObject(
                "INSERT INTO lesson (topic_id, title, position) VALUES (?, 'Ovocie', 1) RETURNING id",
                Long.class, topicId);
        vegetableLessonId = jdbcTemplate.queryForObject(
                "INSERT INTO lesson (topic_id, title, position) VALUES (?, 'Zelenina', 2) RETURNING id",
                Long.class, topicId);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    @BeforeEach
    void clearProgress() {
        jdbcTemplate.update("DELETE FROM user_lesson");
    }

    @Test
    void lessonIsNotStudiedAtStart() {
        // Act
        boolean studied = userLessonDao.isStudied(userId, fruitLessonId);

        // Assert
        assertFalse(studied);
    }

    @Test
    void markStudiedMarksOnlyThatLesson() {
        // Act
        userLessonDao.markStudied(userId, fruitLessonId);

        // Assert
        assertTrue(userLessonDao.isStudied(userId, fruitLessonId));
        assertFalse(userLessonDao.isStudied(userId, vegetableLessonId));
    }

    @Test
    void markStudiedTwiceDoesNotCreateDuplicate() {
        // Act - ON CONFLICT DO NOTHING: druhy zapis sa ticho preskoci
        userLessonDao.markStudied(userId, fruitLessonId);
        userLessonDao.markStudied(userId, fruitLessonId);

        // Assert
        Integer rows = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_lesson WHERE user_id = ? AND lesson_id = ?",
                Integer.class, userId, fruitLessonId);
        assertEquals(1, rows);
    }
}