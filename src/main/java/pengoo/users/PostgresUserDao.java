package pengoo.users;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

// Implementacia UserDao pre PostgreSQL pomocou JdbcTemplate (Spring JDBC).
public class PostgresUserDao implements UserDao {

    private final JdbcTemplate jdbcTemplate;

    // RowMapper prevedie jeden riadok z tabulky users na objekt User
    private final RowMapper<User> userRowMapper = (rs, rowNum) -> new User(
            rs.getLong("id"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("password_hash"),
            rs.getLong("preferred_language_id"),
            rs.getBoolean("is_admin"),
            rs.getTimestamp("created_at").toLocalDateTime()
    );

    public PostgresUserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public User save(User user) {
        // RETURNING id PostgreSQL nam hned vrati id, ktore vytvoril pre novy riadok
        String sql = "INSERT INTO users (username, email, password_hash, preferred_language_id, is_admin, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        Long id = jdbcTemplate.queryForObject(sql, Long.class,
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getPreferredLanguageId(),
                user.isAdmin(),
                user.getCreatedAt());
        user.setId(id);
        return user;
    }

    @Override
    public void update(User user) {
        String sql = "UPDATE users SET username = ?, email = ?, password_hash = ?, preferred_language_id = ?, is_admin = ? "
                + "WHERE id = ?";
        jdbcTemplate.update(sql,
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getPreferredLanguageId(),
                user.isAdmin(),
                user.getId());
    }

    @Override
    public User getById(long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, id);
        if (users.isEmpty()) {
            return null;
        }
        return users.get(0);
    }

    @Override
    public User getByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, email);
        if (users.isEmpty()) {
            return null;
        }
        return users.get(0);
    }

    @Override
    public List<User> getAll() {
        String sql = "SELECT * FROM users ORDER BY id";
        return jdbcTemplate.query(sql, userRowMapper);
    }

    @Override
    public void delete(long id) {
        jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);
    }
}
