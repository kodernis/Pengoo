package pengoo.topics;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import java.util.List;

public class PostgresTopicDao implements TopicDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresTopicDao(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }



    private final RowMapper<Topic> topicRowMapper = (rs, rowNum) -> new Topic(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("description")
    );

    @Override
    public List<Topic> getAll() {
        String sql = "SELECT * FROM topic ORDER BY id";

        return jdbcTemplate.query(sql,topicRowMapper);
    }

    @Override
    public Topic getById(long id) {
        String sql = "SELECT * FROM topic WHERE id = ?";

        List<Topic> topics = jdbcTemplate.query(sql, topicRowMapper, id);

        if(topics.isEmpty()) return null;


        return topics.get(0);
    }

    @Override
    public Topic save(Topic topic) {

        String sql = "INSERT INTO topic (name,description) VALUES(?,?) RETURNING ID";

        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                topic.getName(),
                topic.getDescription()
        );

        topic.setId(id);

        return topic;
    }

    @Override
    public void update(Topic topic) {
        String sql = "UPDATE topic SET name = ?, description = ? WHERE id = ?";

        jdbcTemplate.update(
                sql,
                topic.getName(),
                topic.getDescription(),
                topic.getId()
        );
    }

    @Override
    public void delete(long id) {
        String sql = "DELETE FROM topic WHERE id = ?";

        jdbcTemplate.update(sql,id);
    }
}
