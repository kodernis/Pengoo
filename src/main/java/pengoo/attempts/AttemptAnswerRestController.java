package pengoo.attempts;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pengoo.security.AccessControl;
import java.security.Principal;
import pengoo.Factory;

import java.util.List;

@RestController
public class AttemptAnswerRestController {

    private final AttemptAnswerDao dao =
            Factory.INSTANCE.getAttemptAnswerDao();

    //ulozenie novej odpovede.
    @PostMapping("/attempt-answers/save")
    @ResponseStatus(HttpStatus.CREATED)
    public AttemptAnswer save(@RequestBody AttemptAnswer answer, Principal principal) {

        AccessControl.checkQuestion(
                answer.getAttemptQuestionId(), principal);

        return dao.save(answer);
    }

    //ziskanie vsetkych odpovedi podla ID pokusu.
    @GetMapping("/attempt-answers/get-by-attempt-id/{attemptId}")
    public List<AttemptAnswer> getByAttemptId(@PathVariable long attemptId, Principal principal) {

        AccessControl.checkAttempt(attemptId, principal);

        return dao.getByAttemptId(attemptId);
    }
}