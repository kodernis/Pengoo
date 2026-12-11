package pengoo.materials;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

public class PostgresMaterialTranslationDao implements  MaterialTranslationDao{

    private final JdbcTemplate jdbcTemplate;

    public PostgresMaterialTranslationDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<MaterialTranslation> translationRowMapper =
            (rs, rowNum) ->  new MaterialTranslation(
                    rs.getLong("id"),
                    rs.getLong("material_id"),
                    rs.getLong("language_id"),
                    rs.getString("translation")
            );

    @Override
    public List<MaterialTranslation> getAll() {
        String sql = "SELECT * FROM material_translation ORDER BY material_id, language_id";

        return jdbcTemplate.query(sql, translationRowMapper);
    }

    @Override
    public MaterialTranslation getById(long id) {
        String sql = "SELECT * FROM material_translation WHERE id = ?";
        List<MaterialTranslation> translations = jdbcTemplate.query(sql, translationRowMapper, id);

        if(translations.isEmpty()) return null;
        return translations.get(0);
    }

    @Override
    public List<MaterialTranslation> getByMaterialId(long materialId) {
        String sql = "SELECT * FROM material_translation WHERE material_id = ? ORDER BY id";

        return jdbcTemplate.query(sql, translationRowMapper, materialId);
    }

    @Override
    public List<MaterialTranslation> getByMaterialAndLanguage(long materialId, long languageId) {
    String sql = "SELECT * FROM material_translation WHERE material_id = ? AND language_id = ? ORDER BY id";

    return jdbcTemplate.query(sql,translationRowMapper,materialId,languageId);
    }

    @Override
    public MaterialTranslation save(MaterialTranslation translation) {
        String sql = """
                INSERT INTO material_translation
                (material_id, language_id, translation)
                VALUES(?,?,?)
                RETURNING id
                """;

        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                translation.getMaterialId(),
                translation.getLanguageId(),
                translation.getTranslation()
                );

        translation.setId(id);

        return translation;
    }

    @Override
    public void update(MaterialTranslation translation) {
        String sql = """
                UPDATE material_translation
                SET material_id = ?, language_id = ?, translation = ?
                WHERE id = ?
                """;

        jdbcTemplate.update(
                sql,
                translation.getMaterialId(),
                translation.getLanguageId(),
                translation.getTranslation(),
                translation.getId()
        );
    }

    @Override
    public void delete(long id) {
        String sql = "DELETE FROM material_translation WHERE id = ?";

        jdbcTemplate.update(sql,id);
    }
}
