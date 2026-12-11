package pengoo.attempts;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Timestamp;
import java.util.List;

// Implementacia AttemptDao pre PostgreSQL pomocou JdbcTemplate (Spring JDBC).
public class PostgresAttemptDao implements AttemptDao {

    private final JdbcTemplate jdbcTemplate;

    // RowMapper prevedie jeden riadok z tabulky attempt na objekt Attempt
    private final RowMapper<Attempt> attemptRowMapper = (rs, rowNum) -> {
        Attempt attempt = new Attempt();
        attempt.setId(rs.getLong("id"));
        attempt.setUserId(rs.getLong("user_id"));
        attempt.setLessonId(rs.getLong("lesson_id"));
        attempt.setStartedAt(rs.getTimestamp("started_at").toLocalDateTime());
        // finished_at, score a total_questions mozu byt v databaze NULL
        Timestamp finishedAt = rs.getTimestamp("finished_at");
        if (finishedAt != null) {
            attempt.setFinishedAt(finishedAt.toLocalDateTime());
        }
        attempt.setScore(rs.getObject("score", Integer.class));
        attempt.setTotalQuestions(rs.getObject("total_questions", Integer.class));
        return attempt;
    };

    public PostgresAttemptDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Attempt save(Attempt attempt) {
        String sql = "INSERT INTO attempt (user_id, lesson_id, started_at, finished_at, score, total_questions) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        Long id = jdbcTemplate.queryForObject(sql, Long.class,
                attempt.getUserId(),
                attempt.getLessonId(),
                attempt.getStartedAt(),
                attempt.getFinishedAt(),
                attempt.getScore(),
                attempt.getTotalQuestions());
        attempt.setId(id);
        return attempt;
    }

    @Override
    public void update(Attempt attempt) {
        String sql = "UPDATE attempt SET finished_at = ?, score = ?, total_questions = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                attempt.getFinishedAt(),
                attempt.getScore(),
                attempt.getTotalQuestions(),
                attempt.getId());
    }

    @Override
    public Attempt getById(long id) {
        String sql = "SELECT * FROM attempt WHERE id = ?";
        List<Attempt> attempts = jdbcTemplate.query(sql, attemptRowMapper, id);
        if (attempts.isEmpty()) {
            return null;
        }
        return attempts.get(0);
    }

    @Override
    public List<Attempt> getByUserId(long userId) {
        String sql = "SELECT * FROM attempt WHERE user_id = ? ORDER BY started_at DESC";
        return jdbcTemplate.query(sql, attemptRowMapper, userId);
    }
}
