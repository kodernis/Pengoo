package pengoo.topics;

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

// Test PostgresTopicDao nad docasnou PostgreSQL databazou v Dockeri (Testcontainers, https://java.testcontainers.org).
class PostgresTopicDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static JdbcTemplate jdbcTemplate;
    static TopicDao topicDao;

    @BeforeAll
    static void startDatabase() {
        Factory.fixTimeZone();
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        jdbcTemplate = new JdbcTemplate(dataSource);
        topicDao = new PostgresTopicDao(jdbcTemplate);
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    @BeforeEach
    void clearTopics() {
        jdbcTemplate.update("DELETE FROM lesson");
        jdbcTemplate.update("DELETE FROM topic");
    }

    @Test
    void saveAssignsId() {
        // Act
        Topic saved = topicDao.save(new Topic(null, "Jedlo", "Ovocie a zelenina"));

        // Assert
        assertNotNull(saved.getId());
    }

    @Test
    void getByIdReturnsSavedTopic() {
        // Arrange
        Topic saved = topicDao.save(new Topic(null, "Jedlo", "Ovocie a zelenina"));

        // Act
        Topic found = topicDao.getById(saved.getId());

        // Assert
        assertEquals("Jedlo", found.getName());
        assertEquals("Ovocie a zelenina", found.getDescription());
    }

    @Test
    void getByIdReturnsNullForUnknownId() {
        // Act
        Topic found = topicDao.getById(999999);

        // Assert
        assertNull(found);
    }

    @Test
    void getAllReturnsAllTopics() {
        // Arrange
        topicDao.save(new Topic(null, "Jedlo", null));
        topicDao.save(new Topic(null, "Cestovanie", null));

        // Act
        List<Topic> topics = topicDao.getAll();

        // Assert
        assertEquals(2, topics.size());
    }

    @Test
    void updateChangesNameAndDescription() {
        // Arrange
        Topic saved = topicDao.save(new Topic(null, "Jedlo", null));
        saved.setName("Jedlo a pitie");
        saved.setDescription("Nový popis");

        // Act
        topicDao.update(saved);

        // Assert
        Topic found = topicDao.getById(saved.getId());
        assertEquals("Jedlo a pitie", found.getName());
        assertEquals("Nový popis", found.getDescription());
    }

    @Test
    void deleteRemovesTopic() {
        // Arrange
        Topic saved = topicDao.save(new Topic(null, "Jedlo", null));

        // Act
        topicDao.delete(saved.getId());

        // Assert
        assertNull(topicDao.getById(saved.getId()));
    }
}