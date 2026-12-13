package pengoo.languages;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import pengoo.Factory;

import java.util.List;

@RestController
public class LanguageRestController {

    private final LanguageDao dao = Factory.INSTANCE.getLanguageDao();

    //ziskanie vsetkych jazykov
    @GetMapping("/languages/get-all")
    public List<Language> getAll(){
        return dao.getAll();
    }

    //ziskanie jazyka podla ID
    @GetMapping("/languages/get-by-id/{id}")
    public Language getByid(@PathVariable long id){
        Language language = dao.getById(id);

        if(language == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return language;
    }

    //ziskanie jazyka podla kodu
    @GetMapping("/languages/get-by-code/{code}")
    public Language getByCode(@PathVariable String code){
        Language language = dao.getByCode(code);

        if(language == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return language;
    }

}
