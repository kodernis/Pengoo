package pengoo.exercises;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;
import pengoo.Factory;
import pengoo.attempts.Attempt;
import pengoo.attempts.AttemptQuestion;
import pengoo.attempts.PostgresAttemptAnswerDao;
import pengoo.attempts.PostgresAttemptDao;
import pengoo.attempts.PostgresAttemptQuestionDao;
import pengoo.materials.PostgresLearningMaterialDao;
import pengoo.materials.PostgresMaterialTranslationDao;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test biznis logiky ExerciseService nad docasnou PostgreSQL databazou (Testcontainers, https://java.testcontainers.org).
// Data: lekcia so 4 slovami (s prekladmi) a 1 vetou, v ktorej je slovo "apple".
class ExerciseServiceTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static ExerciseService exerciseService;
    static long userId;
    static long lessonId;
    static long slovakId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        exerciseService = new ExerciseService(
                new PostgresLearningMaterialDao(jdbcTemplate),
                new PostgresMaterialTranslationDao(jdbcTemplate),
                new PostgresAttemptDao(jdbcTemplate),
                new PostgresAttemptQuestionDao(jdbcTemplate),
                new PostgresAttemptAnswerDao(jdbcTemplate));

        slovakId = jdbcTemplate.queryForObject("SELECT id FROM language WHERE code = 'sk'", Long.class);
        userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (username, email, password_hash, preferred_language_id, created_at) "
                        + "VALUES ('test', 'test@test.sk', 'hash', ?, now()) RETURNING id", Long.class, slovakId);
        long topicId = jdbcTemplate.queryForObject(
                "INSERT INTO topic (name) VALUES ('Jedlo') RETURNING id", Long.class);
        lessonId = jdbcTemplate.queryForObject(
                "INSERT INTO lesson (topic_id, title, position) VALUES (?, 'Ovocie', 1) RETURNING id",
                Long.class, topicId);

        addMaterial("apple", "WORD", 1, "jablko");
        addMaterial("pear", "WORD", 2, "hruška");
        addMaterial("plum", "WORD", 3, "slivka");
        addMaterial("banana", "WORD", 4, "banán");
        addMaterial("I eat an apple every day.", "SENTENCE", 5, "Každý deň jem jablko.");
    }

    // pomocna metoda - vlozi material do lekcie a jeho slovensky preklad
    static void addMaterial(String textEn, String type, int position, String translation) {
        long materialId = jdbcTemplate.queryForObject(
                "INSERT INTO learning_material (lesson_id, text_en, material_type, position) "
                        + "VALUES (?, ?, ?, ?) RETURNING id", Long.class, lessonId, textEn, type, position);
        jdbcTemplate.update("INSERT INTO material_translation (material_id, language_id, translation) "
                + "VALUES (?, ?, ?)", materialId, slovakId, translation);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    @BeforeEach
    void clearAttempts() {
        jdbcTemplate.update("DELETE FROM attempt_answer");
        jdbcTemplate.update("DELETE FROM attempt_question");
        jdbcTemplate.update("DELETE FROM attempt");
    }

    @Test
    void startTestCreatesQuestionForEveryMaterial() {
        // Act
        List<AttemptQuestion> questions = exerciseService.startTest(userId, lessonId, slovakId);

        // Assert
        assertEquals(5, questions.size());
    }

    @Test
    void everyQuestionContainsCorrectAnswerInOptions() {
        // Act
        List<AttemptQuestion> questions = exerciseService.startTest(userId, lessonId, slovakId);

        // Assert
        for (AttemptQuestion question : questions) {
            assertTrue(question.getOptions().contains(question.getCorrectAnswer()));
            assertTrue(question.getOptions().size() <= 4);
        }
    }

    @Test
    void sentenceBecomesFillTheGapQuestion() {
        // Act
        List<AttemptQuestion> questions = exerciseService.startTest(userId, lessonId, slovakId);

        // Assert - veta obsahuje slovo "apple", preto z nej vznikne uloha SENTENCE
        AttemptQuestion sentence = null;
        for (AttemptQuestion question : questions) {
            if (question.getExerciseType().equals(ExerciseService.SENTENCE)) {
                sentence = question;
            }
        }
        assertEquals("I eat an _____ every day.", sentence.getQuestionText());
        assertEquals("apple", sentence.getCorrectAnswer());
    }

    @Test
    void answerChecksCorrectness() {
        // Arrange
        List<AttemptQuestion> questions = exerciseService.startTest(userId, lessonId, slovakId);
        AttemptQuestion first = questions.get(0);
        AttemptQuestion second = questions.get(1);

        // Act
        boolean firstCorrect = exerciseService.answer(first, first.getCorrectAnswer());
        boolean secondCorrect = exerciseService.answer(second, "zla odpoved");

        // Assert
        assertTrue(firstCorrect);
        assertFalse(secondCorrect);
    }

    @Test
    void finishTestCountsCorrectAnswers() {
        // Arrange - 2 spravne odpovede, zvysok nespravne
        List<AttemptQuestion> questions = exerciseService.startTest(userId, lessonId, slovakId);
        for (int i = 0; i < questions.size(); i++) {
            AttemptQuestion question = questions.get(i);
            if (i < 2) {
                exerciseService.answer(question, question.getCorrectAnswer());
            } else {
                exerciseService.answer(question, "zla odpoved");
            }
        }

        // Act
        Attempt attempt = exerciseService.finishTest(questions.get(0).getAttemptId());

        // Assert
        assertEquals(2, attempt.getScore());
        assertEquals(5, attempt.getTotalQuestions());
    }
}