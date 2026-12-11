package pengoo.attempts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Implementacia AttemptQuestionDao pre PostgreSQL pomocou JdbcTemplate (Spring JDBC).
public class PostgresAttemptQuestionDao implements AttemptQuestionDao {

    private final JdbcTemplate jdbcTemplate;

    // Jackson (https://github.com/FasterXML/jackson) - prevod zoznamu moznosti na JSON text a spat
    private final ObjectMapper objectMapper = new ObjectMapper();

    // RowMapper prevedie jeden riadok z tabulky attempt_question na objekt AttemptQuestion
    private final RowMapper<AttemptQuestion> questionRowMapper = (rs, rowNum) -> {
        AttemptQuestion question = new AttemptQuestion();
        question.setId(rs.getLong("id"));
        question.setAttemptId(rs.getLong("attempt_id"));
        question.setMaterialId(rs.getLong("material_id"));
        question.setQuestionNumber(rs.getInt("question_number"));
        question.setExerciseType(rs.getString("exercise_type"));
        question.setQuestionText(rs.getString("question_text"));
        question.setCorrectAnswer(rs.getString("correct_answer"));
        question.setOptions(fromJson(rs.getString("options")));
        return question;
    };

    public PostgresAttemptQuestionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public AttemptQuestion save(AttemptQuestion question) {
        // ?::jsonb - PostgreSQL prevedie text na typ JSONB
        String sql = "INSERT INTO attempt_question "
                + "(attempt_id, material_id, question_number, exercise_type, question_text, correct_answer, options) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?::jsonb) RETURNING id";
        Long id = jdbcTemplate.queryForObject(sql, Long.class,
                question.getAttemptId(),
                question.getMaterialId(),
                question.getQuestionNumber(),
                question.getExerciseType(),
                question.getQuestionText(),
                question.getCorrectAnswer(),
                toJson(question.getOptions()));
        question.setId(id);
        return question;
    }

    @Override
    public List<AttemptQuestion> getByAttemptId(long attemptId) {
        String sql = "SELECT * FROM attempt_question WHERE attempt_id = ? ORDER BY question_number";
        return jdbcTemplate.query(sql, questionRowMapper, attemptId);
    }

    // zoznam ["apple", "pear"] -> text '["apple","pear"]'
    private String toJson(List<String> options) {
        if (options == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(options);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Nepodarilo sa ulozit moznosti ako JSON", e);
        }
    }

    // text '["apple","pear"]' -> zoznam ["apple", "pear"]
    private List<String> fromJson(String json) {
        if (json == null) {
            return new ArrayList<>();
        }
        try {
            String[] array = objectMapper.readValue(json, String[].class);
            return new ArrayList<>(Arrays.asList(array));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Nepodarilo sa precitat moznosti z JSON", e);
        }
    }
}
