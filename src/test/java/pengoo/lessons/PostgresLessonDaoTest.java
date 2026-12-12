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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

// Test PostgresLessonDao nad docasnou PostgreSQL databazou v Dockeri (Testcontainers, https://java.testcontainers.org).
class PostgresLessonDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static LessonDao lessonDao;
    static long foodTopicId;
    static long travelTopicId;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        lessonDao = new PostgresLessonDao(jdbcTemplate);

        // lekcia potrebuje temu - vlozime dve priamo cez SQL
        foodTopicId = jdbcTemplate.queryForObject(
                "INSERT INTO topic (name) VALUES ('Jedlo') RETURNING id", Long.class);
        travelTopicId = jdbcTemplate.queryForObject(
                "INSERT INTO topic (name) VALUES ('Cestovanie') RETURNING id", Long.class);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    @BeforeEach
    void clearLessons() {
        jdbcTemplate.update("DELETE FROM lesson");
    }

    @Test
    void saveAssignsId() {
        // Act
        Lesson saved = lessonDao.save(new Lesson(null, foodTopicId, "Ovocie", 1));

        // Assert
        assertNotNull(saved.getId());
    }

    @Test
    void getByIdReturnsSavedLesson() {
        // Arrange
        Lesson saved = lessonDao.save(new Lesson(null, foodTopicId, "Ovocie", 1));

        // Act
        Lesson found = lessonDao.getById(saved.getId());

        // Assert
        assertEquals("Ovocie", found.getTitle());
        assertEquals(foodTopicId, found.getTopicId());
        assertEquals(1, found.getPosition());
    }

    @Test
    void getByIdReturnsNullForUnknownId() {
        // Act
        Lesson found = lessonDao.getById(999999);

        // Assert
        assertNull(found);
    }

    @Test
    void getByTopicIdReturnsOnlyLessonsOfTopicInOrder() {
        // Arrange - ulozime v opacnom poradi a jednu lekciu z inej temy
        lessonDao.save(new Lesson(null, foodTopicId, "Zelenina", 2));
        lessonDao.save(new Lesson(null, foodTopicId, "Ovocie", 1));
        lessonDao.save(new Lesson(null, travelTopicId, "Letisko", 1));

        // Act
        List<Lesson> lessons = lessonDao.getByTopicId(foodTopicId);

        // Assert
        assertEquals(2, lessons.size());
        assertEquals("Ovocie", lessons.get(0).getTitle());
        assertEquals("Zelenina", lessons.get(1).getTitle());
    }

    @Test
    void getAllReturnsLessonsOfAllTopics() {
        // Arrange
        lessonDao.save(new Lesson(null, foodTopicId, "Ovocie", 1));
        lessonDao.save(new Lesson(null, travelTopicId, "Letisko", 1));

        // Act
        List<Lesson> lessons = lessonDao.getAll();

        // Assert
        assertEquals(2, lessons.size());
    }

    @Test
    void updateChangesTitleAndPosition() {
        // Arrange
        Lesson saved = lessonDao.save(new Lesson(null, foodTopicId, "Ovocie", 1));
        saved.setTitle("Ovocie a orechy");
        saved.setPosition(5);

        // Act
        lessonDao.update(saved);

        // Assert
        Lesson found = lessonDao.getById(saved.getId());
        assertEquals("Ovocie a orechy", found.getTitle());
        assertEquals(5, found.getPosition());
    }

    @Test
    void deleteRemovesLesson() {
        // Arrange
        Lesson saved = lessonDao.save(new Lesson(null, foodTopicId, "Ovocie", 1));

        // Act
        lessonDao.delete(saved.getId());

        // Assert
        assertNull(lessonDao.getById(saved.getId()));
    }
}