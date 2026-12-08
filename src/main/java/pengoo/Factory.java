package pengoo;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import pengoo.languages.LanguageDao;
import pengoo.languages.PostgresLanguageDao;
import java.util.TimeZone;

// Factory - jedno miesto, kde sa vytvaraju objekty pre celu aplikaciu (navrhovy vzor Factory).
// enum s jednou hodnotou INSTANCE zaruci, ze Factory existuje iba raz (singleton).
// Kazdy objekt sa vytvori az pri prvom pouziti a potom sa uz iba vracia ten isty.
public enum Factory {
    INSTANCE;

    private JdbcTemplate jdbcTemplate;
    private LanguageDao languageDao;

    public JdbcTemplate getJdbcTemplate() {
        if (jdbcTemplate == null) {
            // Windows hlasi staru casovu zonu "Europe/Kiev", ktoru novsi PostgreSQL nepozna.
            // Preto ju zmenime na nove meno "Europe/Kyiv".
            if (TimeZone.getDefault().getID().equals("Europe/Kiev")) {
                TimeZone.setDefault(TimeZone.getTimeZone("Europe/Kyiv"));
            }
            // HikariCP (https://github.com/brettwooldridge/HikariCP) - connection pool,
            // drzi otvorene spojenia s databazou a pouziva ich opakovane.
            // Udaje musia sediet s docker-compose.yaml.
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:postgresql://localhost:5432/pengoo");
            config.setUsername("pengoo");
            config.setPassword("pengoo");
            jdbcTemplate = new JdbcTemplate(new HikariDataSource(config));
        }
        return jdbcTemplate;
    }

    public LanguageDao getLanguageDao() {
        if (languageDao == null) {
            languageDao = new PostgresLanguageDao(getJdbcTemplate());
        }
        return languageDao;
    }
}