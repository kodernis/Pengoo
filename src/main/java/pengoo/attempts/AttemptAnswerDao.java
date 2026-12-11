package pengoo.attempts;

import java.util.List;

// DAO rozhranie pre odpovede pouzivatela.
public interface AttemptAnswerDao {

    // ulozi novu odpoved a vrati ju aj s novym id
    AttemptAnswer save(AttemptAnswer answer);

    // vsetky odpovede v jednom pokuse (podla poradia otazok)
    List<AttemptAnswer> getByAttemptId(long attemptId);
}
