package pengoo.languages;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;
import java.util.TimeZone;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

// Test PostgresLanguageDao nad skutocnou PostgreSQL databazou v Dockeri.
// Testcontainers (https://java.testcontainers.org) spusti docasny kontajner len pre tento test.
// Do kontajnera sa nakopiruje nas init.sql, takze databaza ma rovnaku schemu ako aplikacia.
class PostgresLanguageDaoTest {

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16")
            .withCopyFileToContainer(MountableFile.forHostPath("init.sql"),
                    "/docker-entrypoint-initdb.d/init.sql");

    static LanguageDao languageDao;

    @BeforeAll
    static void startDatabase() {
        // rovnaka oprava casovej zony ako vo Factory
        if (TimeZone.getDefault().getID().equals("Europe/Kiev")) {
            TimeZone.setDefault(TimeZone.getTimeZone("Europe/Kyiv"));
        }
        postgres.start();
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        languageDao = new PostgresLanguageDao(new JdbcTemplate(dataSource));
    }

    @AfterAll
    static void stopDatabase() {
        postgres.stop();
    }

    @Test
    void getAllReturnsBothLanguages() {
        // Act
        List<Language> languages = languageDao.getAll();

        // Assert
        assertEquals(2, languages.size());
        assertEquals("sk", languages.get(0).getCode());
        assertEquals("uk", languages.get(1).getCode());
    }

    @Test
    void getByCodeFindsUkrainian() {
        // Act
        Language language = languageDao.getByCode("uk");

        // Assert
        assertNotNull(language);
        assertEquals("Ukrajinčina", language.getName());
    }

    @Test
    void getByCodeReturnsNullForUnknownCode() {
        // Act
        Language language = languageDao.getByCode("xx");

        // Assert
        assertNull(language);
    }

    @Test
    void getByIdReturnsSameLanguage() {
        // Arrange
        Language slovak = languageDao.getByCode("sk");

        // Act
        Language language = languageDao.getById(slovak.getId());

        // Assert
        assertNotNull(language);
        assertEquals("Slovenčina", language.getName());
    }
}