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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test PostgresAttemptQuestionDao nad docasnou PostgreSQL databazou v Dockeri (Testcontainers, https://java.testcontainers.org).
class PostgresAttemptQuestionDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static AttemptQuestionDao questionDao;
    static long attemptId;
    static long materialId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        questionDao = new PostgresAttemptQuestionDao(jdbcTemplate);

        // otazka potrebuje pokus a slovo (material), vlozime ich priamo cez SQL
        long userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (username, email, password_hash, preferred_language_id, created_at) "
                        + "VALUES ('test', 'test@test.sk', 'hash', (SELECT id FROM language WHERE code = 'sk'), now()) "
                        + "RETURNING id", Long.class);
        long topicId = jdbcTemplate.queryForObject(
                "INSERT INTO topic (name) VALUES ('Jedlo') RETURNING id", Long.class);
        long lessonId = jdbcTemplate.queryForObject(
                "INSERT INTO lesson (topic_id, title, position) VALUES (?, 'Ovocie', 1) RETURNING id",
                Long.class, topicId);
        materialId = jdbcTemplate.queryForObject(
                "INSERT INTO learning_material (lesson_id, text_en, material_type, position) "
                        + "VALUES (?, 'apple', 'WORD', 1) RETURNING id", Long.class, lessonId);
        attemptId = jdbcTemplate.queryForObject(
                "INSERT INTO attempt (user_id, lesson_id, started_at) VALUES (?, ?, now()) RETURNING id",
                Long.class, userId, lessonId);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    @BeforeEach
    void clearQuestions() {
        jdbcTemplate.update("DELETE FROM attempt_answer");
        jdbcTemplate.update("DELETE FROM attempt_question");
    }

    // pomocna metoda - otazka typu CHOICE so styrmi moznostami
    private AttemptQuestion createQuestion(int number) {
        return new AttemptQuestion(null, attemptId, materialId, number, "CHOICE",
                "apple", "jablko", List.of("jablko", "hruška", "slivka", "banán"));
    }

    @Test
    void saveAssignsId() {
        // Act
        AttemptQuestion saved = questionDao.save(createQuestion(1));

        // Assert
        assertNotNull(saved.getId());
    }

    @Test
    void optionsAreSavedAndLoadedBackFromJson() {
        // Arrange
        questionDao.save(createQuestion(1));

        // Act
        List<AttemptQuestion> questions = questionDao.getByAttemptId(attemptId);

        // Assert
        List<String> options = questions.get(0).getOptions();
        assertEquals(4, options.size());
        assertEquals("jablko", options.get(0));
        assertEquals("banán", options.get(3));
    }

    @Test
    void getByAttemptIdReturnsQuestionsInOrder() {
        // Arrange - ulozime v opacnom poradi
        questionDao.save(createQuestion(2));
        questionDao.save(createQuestion(1));

        // Act
        List<AttemptQuestion> questions = questionDao.getByAttemptId(attemptId);

        // Assert
        assertEquals(2, questions.size());
        assertEquals(1, questions.get(0).getQuestionNumber());
        assertEquals(2, questions.get(1).getQuestionNumber());
    }

    @Test
    void getByAttemptIdReturnsEmptyListForUnknownAttempt() {
        // Act
        List<AttemptQuestion> questions = questionDao.getByAttemptId(999999);

        // Assert
        assertTrue(questions.isEmpty());
    }
}
