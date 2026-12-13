package pengoo.attempts;

import java.util.List;

// dao pre odpovede.
public interface AttemptAnswerDao {

    // ulozenie odpovede, vrati aj id.
    AttemptAnswer save(AttemptAnswer answer);

    // odpovede v pokuse podla poradia otazok.
    List<AttemptAnswer> getByAttemptId(long attemptId);
}
