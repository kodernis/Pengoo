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

// Test PostgresMaterialTranslationDao nad docasnou PostgreSQL databazou v Dockeri (Testcontainers, https://java.testcontainers.org).
class PostgresMaterialTranslationDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static MaterialTranslationDao translationDao;
    static long appleId;
    static long pearId;
    static long slovakId;
    static long ukrainianId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        translationDao = new PostgresMaterialTranslationDao(jdbcTemplate);

        slovakId = jdbcTemplate.queryForObject("SELECT id FROM language WHERE code = 'sk'", Long.class);
        ukrainianId = jdbcTemplate.queryForObject("SELECT id FROM language WHERE code = 'uk'", Long.class);
        long topicId = jdbcTemplate.queryForObject(
                "INSERT INTO topic (name) VALUES ('Jedlo') RETURNING id", Long.class);
        long lessonId = jdbcTemplate.queryForObject(
                "INSERT INTO lesson (topic_id, title, position) VALUES (?, 'Ovocie', 1) RETURNING id",
                Long.class, topicId);
        appleId = jdbcTemplate.queryForObject(
                "INSERT INTO learning_material (lesson_id, text_en, material_type, position) "
                        + "VALUES (?, 'apple', 'WORD', 1) RETURNING id", Long.class, lessonId);
        pearId = jdbcTemplate.queryForObject(
                "INSERT INTO learning_material (lesson_id, text_en, material_type, position) "
                        + "VALUES (?, 'pear', 'WORD', 2) RETURNING id", Long.class, lessonId);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    @BeforeEach
    void clearTranslations() {
        jdbcTemplate.update("DELETE FROM material_translation");
    }

    @Test
    void saveAssignsId() {
        // Act
        MaterialTranslation saved = translationDao.save(new MaterialTranslation(null, appleId, slovakId, "jablko"));

        // Assert
        assertNotNull(saved.getId());
    }

    @Test
    void getByIdReturnsSavedTranslation() {
        // Arrange
        MaterialTranslation saved = translationDao.save(new MaterialTranslation(null, appleId, slovakId, "jablko"));

        // Act
        MaterialTranslation found = translationDao.getById(saved.getId());

        // Assert
        assertEquals("jablko", found.getTranslation());
        assertEquals(appleId, found.getMaterialId());
        assertEquals(slovakId, found.getLanguageId());
    }

    @Test
    void getByIdReturnsNullForUnknownId() {
        // Act
        MaterialTranslation found = translationDao.getById(999999);

        // Assert
        assertNull(found);
    }

    @Test
    void getByMaterialIdReturnsAllLanguagesOfMaterial() {
        // Arrange
        translationDao.save(new MaterialTranslation(null, appleId, slovakId, "jablko"));
        translationDao.save(new MaterialTranslation(null, appleId, ukrainianId, "яблуко"));
        translationDao.save(new MaterialTranslation(null, pearId, slovakId, "hruška"));

        // Act
        List<MaterialTranslation> translations = translationDao.getByMaterialId(appleId);

        // Assert
        assertEquals(2, translations.size());
    }

    @Test
    void getByMaterialAndLanguageReturnsMoreTranslationsInOneLanguage() {
        // Arrange - jedno slovo moze mat viac prekladov v rovnakom jazyku
        translationDao.save(new MaterialTranslation(null, appleId, slovakId, "jablko"));
        translationDao.save(new MaterialTranslation(null, appleId, slovakId, "jabĺčko"));
        translationDao.save(new MaterialTranslation(null, appleId, ukrainianId, "яблуко"));

        // Act
        List<MaterialTranslation> slovak = translationDao.getByMaterialAndLanguage(appleId, slovakId);

        // Assert
        assertEquals(2, slovak.size());
        assertEquals("jablko", slovak.get(0).getTranslation());
        assertEquals("jabĺčko", slovak.get(1).getTranslation());
    }

    @Test
    void getAllReturnsAllTranslations() {
        // Arrange
        translationDao.save(new MaterialTranslation(null, appleId, slovakId, "jablko"));
        translationDao.save(new MaterialTranslation(null, pearId, slovakId, "hruška"));

        // Act
        List<MaterialTranslation> translations = translationDao.getAll();

        // Assert
        assertEquals(2, translations.size());
    }

    @Test
    void updateChangesTranslationText() {
        // Arrange
        MaterialTranslation saved = translationDao.save(new MaterialTranslation(null, appleId, slovakId, "jablka"));
        saved.setTranslation("jablko");

        // Act
        translationDao.update(saved);

        // Assert
        assertEquals("jablko", translationDao.getById(saved.getId()).getTranslation());
    }

    @Test
    void deleteRemovesTranslation() {
        // Arrange
        MaterialTranslation saved = translationDao.save(new MaterialTranslation(null, appleId, slovakId, "jablko"));

        // Act
        translationDao.delete(saved.getId());

        // Assert
        assertNull(translationDao.getById(saved.getId()));
    }
}