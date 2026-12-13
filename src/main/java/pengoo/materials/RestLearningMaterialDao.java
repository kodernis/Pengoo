package pengoo.materials;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import pengoo.rest.RestOperations;

import java.util.List;

public class RestLearningMaterialDao implements LearningMaterialDao {

    private final RestOperations restOperations;

    public RestLearningMaterialDao(RestOperations restOperations) {
        this.restOperations = restOperations;
    }

    //ziskanie vsetkych materialov.
    @Override
    public List<LearningMaterial> getAll() {
        var response = restOperations.GETListRequest("/materials/get-all", LearningMaterial.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie materialu podla ID.
    @Override
    public LearningMaterial getById(long id) {
        var response = restOperations.GETRequest("/materials/get-by-id/" + id, LearningMaterial.class);

        if (response.statusCode() == 404) {
            return null;
        }

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie materialov podla ID lekcie.
    @Override
    public List<LearningMaterial> getByLessonId(long lessonId) {
        var response = restOperations.GETListRequest("/materials/get-by-lesson-id/" + lessonId,
                LearningMaterial.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ulozenie noveho materialu.
    @Override
    public LearningMaterial save(LearningMaterial material) {
        var response = restOperations.POSTRequest(
                "/materials/save", material, LearningMaterial.class);

        // 409 - duplicitny zaznam.
        if (response.statusCode() == 409) {
            throw new DuplicateKeyException("material");
        }

        restOperations.checkStatus(response, 201);
        material.setId(response.body().getId());

        return material;
    }

    //uprava existujuceho materialu.
    @Override
    public void update(LearningMaterial material) {
        var response = restOperations.PUTRequest("/materials/update", material, Void.class);

        // 409 - duplicitny zaznam.
        if (response.statusCode() == 409) {
            throw new DuplicateKeyException("material");
        }

        restOperations.checkStatus(response, 204);
    }

    //odstranenie materialu podla ID.
    @Override
    public void delete(long id) {
        var response = restOperations.DELETERequest("/materials/delete/" + id);

        // 409 - zaznam sa este pouziva (napr. v testoch).
        if (response.statusCode() == 409) {
            throw new DataIntegrityViolationException("material");
        }

        restOperations.checkStatus(response, 204);
    }
}