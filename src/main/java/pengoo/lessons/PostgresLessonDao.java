package pengoo.lessons;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import java.util.List;

public class PostgresLessonDao implements LessonDao{

    private final JdbcTemplate jdbcTemplate;

    public PostgresLessonDao(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }


    private final RowMapper<Lesson> lessonRowMapper = (rs, rowNum) -> new Lesson(
            rs.getLong("id"),
            rs.getLong("topic_id"),
            rs.getString("title"),
            rs.getInt("position")
    );

    @Override
    public List<Lesson> getAll() {
        String sql = "SELECT * FROM lesson ORDER BY topic_id, position";

        return jdbcTemplate.query(sql,lessonRowMapper);
    }

    @Override
    public Lesson getById(long id) {
        String sql = "SELECT * FROM lesson WHERE id = ?";

        List<Lesson> lessons = jdbcTemplate.query(sql, lessonRowMapper, id);

        if(lessons.isEmpty()) return null;

        return lessons.get(0);
    }

    @Override
    public List<Lesson> getByTopicId(long topicId) {
        String sql = "SELECT * FROM lesson WHERE topic_id = ? ORDER BY position";

        return jdbcTemplate.query(sql, lessonRowMapper, topicId);
    }

    @Override
    public Lesson save(Lesson lesson) {
        String sql = "INSERT INTO lesson (topic_id, title, position) VALUES (?, ?, ?) RETURNING id";

        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                lesson.getTopicId(),
                lesson.getTitle(),
                lesson.getPosition()
        );

        lesson.setId(id);

        return lesson;
    }

    @Override
    public void update(Lesson lesson) {
        String sql = "UPDATE lesson SET topic_id = ?, title = ?, position = ? WHERE id = ?";

        jdbcTemplate.update(
                sql,
                lesson.getTopicId(),
                lesson.getTitle(),
                lesson.getPosition(),
                lesson.getId()
        );
    }

    @Override
    public void delete(long id) {
        String sql = "DELETE FROM lesson WHERE id = ?";

        jdbcTemplate.update(sql,id);
    }
}
