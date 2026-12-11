package pengoo.attempts;

import java.util.List;

// DAO rozhranie pre otazky v pokuse.
public interface AttemptQuestionDao {

    // ulozi novu otazku a vrati ju aj s novym id
    AttemptQuestion save(AttemptQuestion question);

    // vsetky otazky pokusu podla poradia
    List<AttemptQuestion> getByAttemptId(long attemptId);
}
