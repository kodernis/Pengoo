package pengoo.attempts;

import java.util.List;

// dao pre otazky.
public interface AttemptQuestionDao {

    // ulozenie otazky, vrati aj id.
    AttemptQuestion save(AttemptQuestion question);

    // otazky pokusu podla poradia.
    List<AttemptQuestion> getByAttemptId(long attemptId);
}
