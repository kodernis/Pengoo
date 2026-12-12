package pengoo.materials;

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
import static org.junit.jupiter.api.Assertions.assertNull;

// Test PostgresLearningMaterialDao nad docasnou PostgreSQL databazou v Dockeri (Testcontainers, https://java.testcontainers.org).
class PostgresLearningMaterialDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static LearningMaterialDao materialDao;
    static long fruitLessonId;
    static long vegetableLessonId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        materialDao = new PostgresLearningMaterialDao(jdbcTemplate);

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
    void clearMaterials() {
        jdbcTemplate.update("DELETE FROM material_translation");
        jdbcTemplate.update("DELETE FROM learning_material");
    }

    // pomocna metoda - slovo v lekcii na danej pozicii
    private LearningMaterial createWord(long lessonId, String textEn, int position) {
        return new LearningMaterial(null, lessonId, textEn, MaterialType.WORD,
                "/ˈæp.əl/", "A1", "media/images/apple.jpg", "media/audio/apple.mp3", position);
    }

    @Test
    void saveAssignsId() {
        // Act
        LearningMaterial saved = materialDao.save(createWord(fruitLessonId, "apple", 1));

        // Assert
        assertNotNull(saved.getId());
    }

    @Test
    void getByIdReturnsAllFields() {
        // Arrange
        LearningMaterial saved = materialDao.save(createWord(fruitLessonId, "apple", 1));

        // Act
        LearningMaterial found = materialDao.getById(saved.getId());

        // Assert - aj enum MaterialType sa musi spravne ulozit a nacitat
        assertEquals("apple", found.getTextEn());
        assertEquals(MaterialType.WORD, found.getMaterialType());
        assertEquals("/ˈæp.əl/", found.getTranscription());
        assertEquals("A1", found.getLevel());
        assertEquals("media/images/apple.jpg", found.getImageUrl());
        assertEquals("media/audio/apple.mp3", found.getAudioUrl());
        assertEquals(1, found.getPosition());
    }

    @Test
    void getByIdReturnsNullForUnknownId() {
        // Act
        LearningMaterial found = materialDao.getById(999999);

        // Assert
        assertNull(found);
    }

    @Test
    void getByLessonIdReturnsOnlyMaterialsOfLessonInOrder() {
        // Arrange - ulozime v opacnom poradi a jeden material z inej lekcie
        materialDao.save(createWord(fruitLessonId, "pear", 2));
        materialDao.save(createWord(fruitLessonId, "apple", 1));
        materialDao.save(createWord(vegetableLessonId, "carrot", 1));

        // Act
        List<LearningMaterial> materials = materialDao.getByLessonId(fruitLessonId);

        // Assert
        assertEquals(2, materials.size());
        assertEquals("apple", materials.get(0).getTextEn());
        assertEquals("pear", materials.get(1).getTextEn());
    }

    @Test
    void getAllReturnsMaterialsOfAllLessons() {
        // Arrange
        materialDao.save(createWord(fruitLessonId, "apple", 1));
        materialDao.save(createWord(vegetableLessonId, "carrot", 1));

        // Act
        List<LearningMaterial> materials = materialDao.getAll();

        // Assert
        assertEquals(2, materials.size());
    }

    @Test
    void updateChangesTextTypeAndPosition() {
        // Arrange
        LearningMaterial saved = materialDao.save(createWord(fruitLessonId, "apple", 1));
        saved.setTextEn("I like apples.");
        saved.setMaterialType(MaterialType.SENTENCE);
        saved.setPosition(3);

        // Act
        materialDao.update(saved);

        // Assert
        LearningMaterial found = materialDao.getById(saved.getId());
        assertEquals("I like apples.", found.getTextEn());
        assertEquals(MaterialType.SENTENCE, found.getMaterialType());
        assertEquals(3, found.getPosition());
    }

    @Test
    void deleteRemovesMaterial() {
        // Arrange
        LearningMaterial saved = materialDao.save(createWord(fruitLessonId, "apple", 1));

        // Act
        materialDao.delete(saved.getId());

        // Assert
        assertNull(materialDao.getById(saved.getId()));
    }
}