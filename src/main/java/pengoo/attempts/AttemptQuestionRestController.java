package pengoo.attempts;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pengoo.security.AccessControl;
import java.security.Principal;
import pengoo.Factory;

import java.util.List;

@RestController
public class AttemptQuestionRestController {

    private final AttemptQuestionDao dao =
            Factory.INSTANCE.getAttemptQuestionDao();

    //ulozenie novej otazky.
    @PostMapping("/attempt-questions/save")
    @ResponseStatus(HttpStatus.CREATED)
    public AttemptQuestion save(@RequestBody AttemptQuestion question, Principal principal) {

        AccessControl.checkAttempt(question.getAttemptId(), principal);

        return dao.save(question);
    }

    //ziskanie vsetkych otazok podla ID pokusu.
    @GetMapping("/attempt-questions/get-by-attempt-id/{attemptId}")
    public List<AttemptQuestion> getByAttemptId(@PathVariable long attemptId, Principal principal) {

        AccessControl.checkAttempt(attemptId, principal);

        return dao.getByAttemptId(attemptId);
    }
}