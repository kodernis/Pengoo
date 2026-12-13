package pengoo.lessons;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pengoo.Factory;

import java.util.List;

@RestController
public class LessonRestController {

    private final LessonDao dao = Factory.INSTANCE.getLessonDao();

    //zikanie vsetkych lekcij
    @GetMapping("/lessons/get-all")
    public List<Lesson> getAll(){
        return dao.getAll();
    }

    //ziskanie lekcie podla ID
    @GetMapping("/lessons/get-by-id/{id}")
    public Lesson getById(@PathVariable long id){
        Lesson lesson = dao.getById(id);

        if(lesson == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return lesson;
    }

    //ziskanie lekscii podla ID temy

    @GetMapping("/lessons/get-by-topic-id/{topicId}")
    public List<Lesson> getByTopicId(@PathVariable long topicId){
        return dao.getByTopicId(topicId);
    }

    //ulozenie novej lekcie
    @PostMapping("/lessons/save")
    @ResponseStatus(HttpStatus.CREATED)
    public Lesson save(@RequestBody Lesson lesson){
        return dao.save(lesson);
    }


    @PutMapping("/lessons/update")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@RequestBody Lesson lesson){
        dao.update(lesson);
    }

    @DeleteMapping("/lessons/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id){
        dao.delete(id);
    }
}
