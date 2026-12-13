package pengoo.materials;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import pengoo.rest.RestOperations;

import java.util.List;

public class RestMaterialTranslationDao
        implements MaterialTranslationDao {

    private final RestOperations restOperations;

    public RestMaterialTranslationDao(RestOperations restOperations) {
        this.restOperations = restOperations;
    }

    //ziskanie vsetkych prekladov.
    @Override
    public List<MaterialTranslation> getAll() {
        var response = restOperations.GETListRequest(
                "/translations/get-all", MaterialTranslation.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie prekladu podla ID.
    @Override
    public MaterialTranslation getById(long id) {
        var response = restOperations.GETRequest(
                "/translations/get-by-id/" + id,
                MaterialTranslation.class);

        if (response.statusCode() == 404) {
            return null;
        }

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie prekladov podla ID materialu.
    @Override
    public List<MaterialTranslation> getByMaterialId(long materialId) {
        var response = restOperations.GETListRequest(
                "/translations/get-by-material-id/" + materialId,
                MaterialTranslation.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie prekladov podla materialu a jazyka.
    @Override
    public List<MaterialTranslation> getByMaterialAndLanguage(
            long materialId, long languageId) {

        var response = restOperations.GETListRequest(
                "/translations/get-by-material-and-language/"
                        + materialId + "/" + languageId,
                MaterialTranslation.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ulozenie noveho prekladu.
    @Override
    public MaterialTranslation save(MaterialTranslation translation) {
        var response = restOperations.POSTRequest(
                "/translations/save", translation,
                MaterialTranslation.class);

        // 409 - duplicitny zaznam.
        if (response.statusCode() == 409) {
            throw new DuplicateKeyException("translation");
        }

        restOperations.checkStatus(response, 201);
        translation.setId(response.body().getId());

        return translation;
    }

    //uprava existujuceho prekladu.
    @Override
    public void update(MaterialTranslation translation) {
        var response = restOperations.PUTRequest(
                "/translations/update", translation, Void.class);

        // 409 - duplicitny zaznam.
        if (response.statusCode() == 409) {
            throw new DuplicateKeyException("translation");
        }

        restOperations.checkStatus(response, 204);
    }

    //odstranenie prekladu podla ID.
    @Override
    public void delete(long id) {
        var response = restOperations.DELETERequest(
                "/translations/delete/" + id);

        // 409 - zaznam sa este pouziva (napr. v testoch).
        if (response.statusCode() == 409) {
            throw new DataIntegrityViolationException("translation");
        }

        restOperations.checkStatus(response, 204);
    }
}