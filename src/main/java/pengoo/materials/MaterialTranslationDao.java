package pengoo.materials;

import java.util.List;

public interface MaterialTranslationDao {

    List<MaterialTranslation> getAll();
    MaterialTranslation getById(long id);
    List<MaterialTranslation> getByMaterialId(long materialId);

    List<MaterialTranslation> getByMaterialAndLanguage(long materialId, long languageId);

    //Pre admina
    MaterialTranslation save(MaterialTranslation translation);
    void update(MaterialTranslation translation);
    void delete(long id);

}
