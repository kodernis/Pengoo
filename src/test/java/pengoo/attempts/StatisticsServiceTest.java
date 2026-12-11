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
import pengoo.lessons.PostgresLessonDao;
import pengoo.topics.PostgresTopicDao;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Test biznis logiky StatisticsService nad docasnou PostgreSQL databazou (Testcontainers, https://java.testcontainers.org).
// Data: jedna tema s dvoma lekciami a jeden pouzivatel.
class StatisticsServiceTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static AttemptDao attemptDao;
    static StatisticsService statisticsService;
    static long userId;
    static long firstLessonId;
    static long secondLessonId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        attemptDao = new PostgresAttemptDao(jdbcTemplate);
        statisticsService = new StatisticsService(attemptDao,
                new PostgresLessonDao(jdbcTemplate), new PostgresTopicDao(jdbcTemplate));

        userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (username, email, password_hash, preferred_language_id, created_at) "
                        + "VALUES ('test', 'test@test.sk', 'hash', (SELECT id FROM language WHERE code = 'sk'), now()) "
                        + "RETURNING id", Long.class);
        long topicId = jdbcTemplate.queryForObject(
                "INSERT INTO topic (name) VALUES ('Jedlo') RETURNING id", Long.class);
        firstLessonId = jdbcTemplate.queryForObject(
                "INSERT INTO lesson (topic_id, title, position) VALUES (?, 'Ovocie', 1) RETURNING id",
                Long.class, topicId);
        secondLessonId = jdbcTemplate.queryForObject(
                "INSERT INTO lesson (topic_id, title, position) VALUES (?, 'Zelenina', 2) RETURNING id",
                Long.class, topicId);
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

    // pomocna metoda - dokonceny test z lekcie s danym skore z 10 otazok
    private void saveFinishedAttempt(long lessonId, int score) {
        attemptDao.save(new Attempt(null, userId, lessonId,
                LocalDateTime.now(), LocalDateTime.now(), score, 10));
    }

    @Test
    void unfinishedAttemptIsNotCounted() {
        // Arrange - test bez finishedAt (pouzivatel ho nedokoncil)
        attemptDao.save(new Attempt(null, userId, firstLessonId, LocalDateTime.now(), null, null, 10));

        // Act
        int finished = statisticsService.getFinishedAttempts(userId).size();

        // Assert
        assertEquals(0, finished);
    }

    @Test
    void sameLessonTwiceCountsAsOneCompletedLesson() {
        // Arrange
        saveFinishedAttempt(firstLessonId, 7);
        saveFinishedAttempt(firstLessonId, 10);

        // Act
        int completedLessons = statisticsService.countCompletedLessons(userId);

        // Assert
        assertEquals(1, completedLessons);
    }

    @Test
    void topicIsNotCompletedWhenOneLessonIsMissing() {
        // Arrange - dokoncena iba prva z dvoch lekcii
        saveFinishedAttempt(firstLessonId, 10);

        // Act
        int completedTopics = statisticsService.countCompletedTopics(userId);

        // Assert
        assertEquals(0, completedTopics);
    }

    @Test
    void topicIsCompletedWhenAllLessonsAreCompleted() {
        // Arrange
        saveFinishedAttempt(firstLessonId, 10);
        saveFinishedAttempt(secondLessonId, 6);

        // Act
        int completedTopics = statisticsService.countCompletedTopics(userId);

        // Assert
        assertEquals(1, completedTopics);
    }
}