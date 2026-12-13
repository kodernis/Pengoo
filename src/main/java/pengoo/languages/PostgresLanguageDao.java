package pengoo.languages;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

// LanguageDao cez JdbcTemplate.
public class PostgresLanguageDao implements LanguageDao {

    private final JdbcTemplate jdbcTemplate;

    // riadok z db -> Language.
    private final RowMapper<Language> languageRowMapper = (rs, rowNum) -> new Language(
            rs.getLong("id"),
            rs.getString("code"),
            rs.getString("name")
    );

    // JdbcTemplate dostaneme z factory alebo z testu.
    public PostgresLanguageDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Language> getAll() {
        String sql = "SELECT id, code, name FROM language ORDER BY id";
        return jdbcTemplate.query(sql, languageRowMapper);
    }

    @Override
    public Language getById(long id) {
        String sql = "SELECT id, code, name FROM language WHERE id = ?";
        List<Language> languages = jdbcTemplate.query(sql, languageRowMapper, id);
        if (languages.isEmpty()) {
            return null;
        }
        return languages.get(0);
    }

    @Override
    public Language getByCode(String code) {
        String sql = "SELECT id, code, name FROM language WHERE code = ?";
        List<Language> languages = jdbcTemplate.query(sql, languageRowMapper, code);
        if (languages.isEmpty()) {
            return null;
        }
        return languages.get(0);
    }
}