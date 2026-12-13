package pengoo.attempts;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pengoo.security.AccessControl;
import java.security.Principal;
import pengoo.Factory;

import java.util.List;

@RestController
public class AttemptRestController {

    private final AttemptDao dao = Factory.INSTANCE.getAttemptDao();

    //ulozenie noveho pokusu.
    @PostMapping("/attempts/save")
    @ResponseStatus(HttpStatus.CREATED)
    public Attempt save(@RequestBody Attempt attempt, Principal principal) {

        AccessControl.checkUser(attempt.getUserId(), principal);

        return dao.save(attempt);
    }

    //aktualizacia vysledkov pokusu.
    @PutMapping("/attempts/update")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@RequestBody Attempt attempt, Principal principal) {

        AccessControl.checkAttempt(attempt.getId(), principal);

        dao.update(attempt);
    }

    //ziskanie pokusu podla ID.
    @GetMapping("/attempts/get-by-id/{id}")
    public Attempt getById(@PathVariable long id, Principal principal) {

        AccessControl.checkAttempt(id, principal);

        return dao.getById(id);
    }

    //ziskanie vsetkych pokusov pouzivatela.
    @GetMapping("/attempts/get-by-user-id/{userId}")
    public List<Attempt> getByUserId(@PathVariable long userId, Principal principal) {

        AccessControl.checkUser(userId, principal);

        return dao.getByUserId(userId);
    }
}