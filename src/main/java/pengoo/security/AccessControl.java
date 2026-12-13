package pengoo.security;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pengoo.Factory;
import pengoo.attempts.Attempt;
import pengoo.users.User;

import java.security.Principal;
import java.util.Objects;

public class AccessControl {

    //ziskanie aktualne prihlaseneho pouzivatela.
    public static User getCurrentUser(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        User user = Factory.INSTANCE.getUserDao()
                .getByEmail(principal.getName());

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return user;
    }

    //kontrola vlastnika udajov.
    public static void checkUser(Long userId, Principal principal) {
        User user = getCurrentUser(principal);

        if (!Objects.equals(user.getId(), userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    //kontrola vlastnika pokusu.
    public static void checkAttempt(Long attemptId, Principal principal) {
        if (attemptId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Attempt attempt = Factory.INSTANCE.getAttemptDao()
                .getById(attemptId);

        if (attempt == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        checkUser(attempt.getUserId(), principal);
    }

    //kontrola vlastnika otazky.
    public static void checkQuestion(Long questionId, Principal principal) {
        if (questionId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        String sql = "SELECT attempt_id FROM attempt_question WHERE id = ?";

        var ids = Factory.INSTANCE.getJdbcTemplate()
                .queryForList(sql, Long.class, questionId);

        if (ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        checkAttempt(ids.get(0), principal);
    }
}