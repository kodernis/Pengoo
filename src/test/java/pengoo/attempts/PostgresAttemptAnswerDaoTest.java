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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test PostgresAttemptAnswerDao nad docasnou PostgreSQL databazou v Dockeri (Testcontainers, https://java.testcontainers.org).
class PostgresAttemptAnswerDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static AttemptAnswerDao answerDao;
    static long attemptId;
    static long firstQuestionId;
    static long secondQuestionId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        answerDao = new PostgresAttemptAnswerDao(jdbcTemplate);

        // odpoved potrebuje otazku, otazka pokus a slovo - vlozime ich priamo cez SQL
        long userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (username, email, password_hash, preferred_language_id, created_at) "
                        + "VALUES ('test', 'test@test.sk', 'hash', (SELECT id FROM language WHERE code = 'sk'), now()) "
                        + "RETURNING id", Long.class);
        long topicId = jdbcTemplate.queryForObject(
                "INSERT INTO topic (name) VALUES ('Jedlo') RETURNING id", Long.class);
        long lessonId = jdbcTemplate.queryForObject(
                "INSERT INTO lesson (topic_id, title, position) VALUES (?, 'Ovocie', 1) RETURNING id",
                Long.class, topicId);
        long materialId = jdbcTemplate.queryForObject(
                "INSERT INTO learning_material (lesson_id, text_en, material_type, position) "
                        + "VALUES (?, 'apple', 'WORD', 1) RETURNING id", Long.class, lessonId);
        attemptId = jdbcTemplate.queryForObject(
                "INSERT INTO attempt (user_id, lesson_id, started_at) VALUES (?, ?, now()) RETURNING id",
                Long.class, userId, lessonId);
        firstQuestionId = jdbcTemplate.queryForObject(
                "INSERT INTO attempt_question (attempt_id, material_id, question_number, exercise_type, question_text, correct_answer) "
                        + "VALUES (?, ?, 1, 'CHOICE', 'apple', 'jablko') RETURNING id",
                Long.class, attemptId, materialId);
        secondQuestionId = jdbcTemplate.queryForObject(
                "INSERT INTO attempt_question (attempt_id, material_id, question_number, exercise_type, question_text, correct_answer) "
                        + "VALUES (?, ?, 2, 'CHOICE', 'apple', 'jablko') RETURNING id",
                Long.class, attemptId, materialId);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    @BeforeEach
    void clearAnswers() {
        jdbcTemplate.update("DELETE FROM attempt_answer");
    }

    @Test
    void saveAssignsId() {
        // Arrange
        AttemptAnswer answer = new AttemptAnswer(null, firstQuestionId, "jablko", true, LocalDateTime.now());

        // Act
        AttemptAnswer saved = answerDao.save(answer);

        // Assert
        assertNotNull(saved.getId());
    }

    @Test
    void getByAttemptIdReturnsAnswersInQuestionOrder() {
        // Arrange - druha otazka je zodpovedana zle, ulozime ju ako prvu
        answerDao.save(new AttemptAnswer(null, secondQuestionId, "hruška", false, LocalDateTime.now()));
        answerDao.save(new AttemptAnswer(null, firstQuestionId, "jablko", true, LocalDateTime.now()));

        // Act
        List<AttemptAnswer> answers = answerDao.getByAttemptId(attemptId);

        // Assert
        assertEquals(2, answers.size());
        assertEquals(firstQuestionId, answers.get(0).getAttemptQuestionId());
        assertTrue(answers.get(0).isCorrect());
        assertEquals("hruška", answers.get(1).getSubmittedAnswer());
        assertFalse(answers.get(1).isCorrect());
    }

    @Test
    void getByAttemptIdReturnsEmptyListForUnknownAttempt() {
        // Act
        List<AttemptAnswer> answers = answerDao.getByAttemptId(999999);

        // Assert
        assertTrue(answers.isEmpty());
    }
}
