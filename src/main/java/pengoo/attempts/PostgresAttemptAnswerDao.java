package pengoo.attempts;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

// AttemptAnswerDao cez JdbcTemplate.
public class PostgresAttemptAnswerDao implements AttemptAnswerDao {

    private final JdbcTemplate jdbcTemplate;

    // riadok z db -> AttemptAnswer.
    private final RowMapper<AttemptAnswer> answerRowMapper = (rs, rowNum) -> new AttemptAnswer(
            rs.getLong("id"),
            rs.getLong("attempt_question_id"),
            rs.getString("submitted_answer"),
            rs.getBoolean("is_correct"),
            rs.getTimestamp("answered_at").toLocalDateTime()
    );

    public PostgresAttemptAnswerDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public AttemptAnswer save(AttemptAnswer answer) {
        String sql = "INSERT INTO attempt_answer (attempt_question_id, submitted_answer, is_correct, answered_at) "
                + "VALUES (?, ?, ?, ?) RETURNING id";
        Long id = jdbcTemplate.queryForObject(sql, Long.class,
                answer.getAttemptQuestionId(),
                answer.getSubmittedAnswer(),
                answer.isCorrect(),
                answer.getAnsweredAt());
        answer.setId(id);
        return answer;
    }

    @Override
    public List<AttemptAnswer> getByAttemptId(long attemptId) {
        // odpoved nema attempt_id, preto JOIN s otazkou.
        String sql = "SELECT aa.* FROM attempt_answer aa "
                + "JOIN attempt_question aq ON aa.attempt_question_id = aq.id "
                + "WHERE aq.attempt_id = ? ORDER BY aq.question_number";
        return jdbcTemplate.query(sql, answerRowMapper, attemptId);
    }
}
