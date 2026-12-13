package pengoo.materials;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pengoo.Factory;

import java.util.List;

@RestController
public class LearningMaterialRestController {

    private final LearningMaterialDao dao =
            Factory.INSTANCE.getLearningMaterialDao();

    //ziskanie vsetkych materialov.
    @GetMapping("/materials/get-all")
    public List<LearningMaterial> getAll() {
        return dao.getAll();
    }

    //ziskanie materialu podla ID.
    @GetMapping("/materials/get-by-id/{id}")
    public LearningMaterial getById(@PathVariable long id) {
        LearningMaterial material = dao.getById(id);

        if (material == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return material;
    }

    //ziskanie materialov podla ID lekcie.
    @GetMapping("/materials/get-by-lesson-id/{lessonId}")
    public List<LearningMaterial> getByLessonId(@PathVariable long lessonId) {
        return dao.getByLessonId(lessonId);
    }

    //ulozenie noveho materialu.
    @PostMapping("/materials/save")
    @ResponseStatus(HttpStatus.CREATED)
    public LearningMaterial save(@RequestBody LearningMaterial material) {
        return dao.save(material);
    }

    //uprava existujuceho materialu.
    @PutMapping("/materials/update")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@RequestBody LearningMaterial material) {
        dao.update(material);
    }

    //odstranenie materialu podla ID.
    @DeleteMapping("/materials/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        dao.delete(id);
    }
}