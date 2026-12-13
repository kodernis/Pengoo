package pengoo.materials;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pengoo.Factory;

import java.util.List;

@RestController
public class MaterialTranslationRestController {

    private final MaterialTranslationDao dao =
            Factory.INSTANCE.getMaterialTranslationDao();

    //ziskanie vsetkych prekladov.
    @GetMapping("/translations/get-all")
    public List<MaterialTranslation> getAll() {
        return dao.getAll();
    }

    //ziskanie prekladu podla ID.
    @GetMapping("/translations/get-by-id/{id}")
    public MaterialTranslation getById(@PathVariable long id) {
        MaterialTranslation translation = dao.getById(id);

        if (translation == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return translation;
    }

    //ziskanie prekladov podla ID materialu.
    @GetMapping("/translations/get-by-material-id/{materialId}")
    public List<MaterialTranslation> getByMaterialId(
            @PathVariable long materialId) {

        return dao.getByMaterialId(materialId);
    }

    //ziskanie prekladov podla materialu a jazyka.
    @GetMapping("/translations/get-by-material-and-language/{materialId}/{languageId}")
    public List<MaterialTranslation> getByMaterialAndLanguage(
            @PathVariable long materialId,
            @PathVariable long languageId) {

        return dao.getByMaterialAndLanguage(materialId, languageId);
    }

    //ulozenie noveho prekladu.
    @PostMapping("/translations/save")
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialTranslation save(
            @RequestBody MaterialTranslation translation) {

        return dao.save(translation);
    }

    //uprava existujuceho prekladu.
    @PutMapping("/translations/update")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@RequestBody MaterialTranslation translation) {
        dao.update(translation);
    }

    //odstranenie prekladu podla ID.
    @DeleteMapping("/translations/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        dao.delete(id);
    }
}