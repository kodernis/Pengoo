package pengoo.topics;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pengoo.Factory;

import java.util.List;

@RestController
public class TopicRestController {

    private final TopicDao dao = Factory.INSTANCE.getTopicDao();

    @GetMapping("/topics/get-all")
    public List<Topic> getAll(){
        return dao.getAll();
    }

    @GetMapping("/topics/get-by-id/{id}")
    public Topic getById(@PathVariable long id){
        Topic topic = dao.getById(id);

        if(topic==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return topic;
    }

    @PostMapping("/topics/save")
    @ResponseStatus(HttpStatus.CREATED)
    public Topic save(@RequestBody Topic topic){
        return dao.save(topic);
    }

    @PostMapping("/topics/update")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@RequestBody Topic topic){
        dao.update(topic);
    }

    @DeleteMapping("/topics/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id){
        dao.delete(id);
    }
}
