package pengoo.materials;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

public class PostgresLearningMaterialDao implements LearningMaterialDao{

    private final JdbcTemplate jdbcTemplate;

    public PostgresLearningMaterialDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<LearningMaterial> materialRowMapper = (rs, rowNum) ->
            new LearningMaterial(
                    rs.getLong("id"),
                    rs.getLong("lesson_id"),
                    rs.getString("text_en"),
                    MaterialType.valueOf(rs.getString("material_type")),
                    rs.getString("transcription"),
                    rs.getString("level"),
                    rs.getString("image_url"),
                    rs.getString("audio_url"),
                    rs.getInt("position")
            );

    @Override
    public List<LearningMaterial> getAll() {
        String sql = "SELECT * FROM learning_material ORDER BY lesson_id, position";

        return jdbcTemplate.query(sql,materialRowMapper);
    }

    @Override
    public LearningMaterial getById(long id) {
        String sql = "SELECT * FROM learning_material WHERE id = ?";

        List<LearningMaterial> materials = jdbcTemplate.query(sql,  materialRowMapper, id);

        if(materials.isEmpty()) return null;

        return materials.get(0);
    }

    @Override
    public List<LearningMaterial> getByLessonId(long lessonId) {
        String sql = "SELECT * FROM learning_material WHERE lesson_id = ? ORDER BY position";

        return jdbcTemplate.query(sql, materialRowMapper, lessonId);
    }

    @Override
    public LearningMaterial save(LearningMaterial material) {
        String sql = """
            INSERT INTO learning_material
            (lesson_id, text_en, material_type, transcription,
            level, image_url, audio_url, position)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING id
            """;

        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                material.getLessonId(),
                material.getTextEn(),
                material.getMaterialType().name(),
                material.getTranscription(),
                material.getLevel(),
                material.getImageUrl(),
                material.getAudioUrl(),
                material.getPosition()
        );

        material.setId(id);

        return material;
    }

    @Override
    public void update(LearningMaterial material) {
        String sql = """
            UPDATE learning_material
            SET lesson_id = ?, text_en = ?, material_type = ?,
                transcription = ?, level = ?, image_url = ?,
                audio_url = ?, position = ?
            WHERE id = ?
            """;

        jdbcTemplate.update(
                sql,
                material.getLessonId(),
                material.getTextEn(),
                material.getMaterialType().name(),
                material.getTranscription(),
                material.getLevel(),
                material.getImageUrl(),
                material.getAudioUrl(),
                material.getPosition(),
                material.getId()
        );
    }

    @Override
    public void delete(long id) {
        String sql = "DELETE FROM learning_material WHERE id = ?";

        jdbcTemplate.update(sql, id);
    }
}
