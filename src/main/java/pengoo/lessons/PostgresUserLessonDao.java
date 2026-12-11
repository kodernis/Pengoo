package pengoo.lessons;

import org.springframework.jdbc.core.JdbcTemplate;

public class PostgresUserLessonDao implements UserLessonDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresUserLessonDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean isStudied(long userId, long lessonId) {
        String sql = """
            SELECT EXISTS (
                SELECT 1 FROM user_lesson
                WHERE user_id = ? AND lesson_id = ?
            )
            """;
        //EXIST vrati TRUE alebo FALSE
        return jdbcTemplate.queryForObject(sql, Boolean.class, userId, lessonId);
    }

    @Override
    public void markStudied(long userId, long lessonId) {
        String sql = """
            INSERT INTO user_lesson (user_id, lesson_id, studied_at)
            VALUES (?, ?, CURRENT_TIMESTAMP)
            ON CONFLICT (user_id, lesson_id) DO NOTHING
            """;
        //ON CONFLICT .. DO NOTHING - Ak uz pouzivatel dokoncil lekciu, nevytvarame dalsi zaznam.

        jdbcTemplate.update(sql, userId, lessonId);
    }
}