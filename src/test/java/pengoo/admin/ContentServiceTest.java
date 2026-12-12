package pengoo.admin;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;
import pengoo.Factory;
import pengoo.lessons.Lesson;
import pengoo.lessons.PostgresLessonDao;
import pengoo.materials.LearningMaterial;
import pengoo.materials.MaterialTranslation;
import pengoo.materials.MaterialType;
import pengoo.materials.PostgresLearningMaterialDao;
import pengoo.materials.PostgresMaterialTranslationDao;
import pengoo.topics.PostgresTopicDao;
import pengoo.topics.Topic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Test biznis logiky admin panelu (ContentService): validacia, obsadena pozicia,
// CASCADE a RESTRICT pri mazani. Docasna PostgreSQL databaza cez Testcontainers (https://java.testcontainers.org).
class ContentServiceTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static ContentService contentService;
    static long slovakId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        contentService = new ContentService(
                new PostgresTopicDao(jdbcTemplate),
                new PostgresLessonDao(jdbcTemplate),
                new PostgresLearningMaterialDao(jdbcTemplate),
                new PostgresMaterialTranslationDao(jdbcTemplate));
        slovakId = jdbcTemplate.queryForObject("SELECT id FROM language WHERE code = 'sk'", Long.class);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    // vdaka ON DELETE CASCADE staci vymazat pokusy, pouzivatelov a temy
    @BeforeEach
    void clearContent() {
        jdbcTemplate.update("DELETE FROM attempt");
        jdbcTemplate.update("DELETE FROM users");
        jdbcTemplate.update("DELETE FROM topic");
    }

    // pomocna metoda - tema s jednou lekciou na pozicii 1
    private Lesson createTopicWithLesson() {
        Topic topic = new Topic(null, "Jedlo", "Ovocie a zelenina");
        contentService.saveTopic(topic);
        Lesson lesson = new Lesson(null, topic.getId(), "Ovocie", 1);
        contentService.saveLesson(lesson);
        return lesson;
    }

    @Test
    void topicWithEmptyNameIsRejected() {
        // Act + Assert
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                contentService.saveTopic(new Topic(null, "", null)));
        assertEquals("admin.error.topicName", e.getMessage());
    }

    @Test
    void lessonWithInvalidPositionIsRejected() {
        // Arrange
        Lesson lesson = createTopicWithLesson();

        // Act + Assert - pozicia 0 nie je povolena
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                contentService.saveLesson(new Lesson(null, lesson.getTopicId(), "Zelenina", 0)));
        assertEquals("admin.error.position", e.getMessage());
    }

    @Test
    void lessonOnOccupiedPositionIsRejected() {
        // Arrange - lekcia Ovocie je na pozicii 1
        Lesson lesson = createTopicWithLesson();

        // Act + Assert - druha lekcia na rovnaku poziciu v tej istej teme
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                contentService.saveLesson(new Lesson(null, lesson.getTopicId(), "Zelenina", 1)));
        assertEquals("admin.error.positionTaken", e.getMessage());
    }

    @Test
    void duplicateTranslationIsRejected() {
        // Arrange
        Lesson lesson = createTopicWithLesson();
        LearningMaterial apple = new LearningMaterial(null, lesson.getId(), "apple", MaterialType.WORD,
                null, "A1", null, null, 1);
        contentService.saveMaterial(apple);
        contentService.saveTranslation(new MaterialTranslation(null, apple.getId(), slovakId, "jablko"));

        // Act + Assert - rovnaky preklad v rovnakom jazyku druhy raz
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                contentService.saveTranslation(new MaterialTranslation(null, apple.getId(), slovakId, "jablko")));
        assertEquals("admin.error.translationDuplicate", e.getMessage());
    }

    @Test
    void deleteTopicAlsoDeletesLessonsMaterialsAndTranslations() {
        // Arrange
        Lesson lesson = createTopicWithLesson();
        LearningMaterial apple = new LearningMaterial(null, lesson.getId(), "apple", MaterialType.WORD,
                null, null, null, null, 1);
        contentService.saveMaterial(apple);
        contentService.saveTranslation(new MaterialTranslation(null, apple.getId(), slovakId, "jablko"));
        Topic topic = contentService.getTopics().get(0);

        // Act
        contentService.deleteTopic(topic);

        // Assert - ON DELETE CASCADE vymazal vsetko pod temou
        assertEquals(0, contentService.getLessons().size());
        assertEquals(0, contentService.getMaterials().size());
        assertEquals(0, contentService.getTranslations().size());
    }

    @Test
    void lessonWithTestHistoryCannotBeDeleted() {
        // Arrange - pouzivatel uz robil test z lekcie
        Lesson lesson = createTopicWithLesson();
        long userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (username, email, password_hash, preferred_language_id, created_at) "
                        + "VALUES ('test', 'test@test.sk', 'hash', ?, now()) RETURNING id", Long.class, slovakId);
        jdbcTemplate.update("INSERT INTO attempt (user_id, lesson_id, started_at) VALUES (?, ?, now())",
                userId, lesson.getId());

        // Act + Assert - ON DELETE RESTRICT chrani historiu testov
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                contentService.deleteLesson(lesson));
        assertEquals("admin.error.lessonInUse", e.getMessage());
        assertEquals(1, contentService.getLessons().size());
    }
}
