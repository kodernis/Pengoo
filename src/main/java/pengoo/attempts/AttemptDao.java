package pengoo.attempts;

import java.util.List;

// dao pre pokusy.
public interface AttemptDao {

    // ulozenie pokusu, vrati aj id.
    Attempt save(Attempt attempt);

    // koniec testu - cas, skore, pocet otazok.
    void update(Attempt attempt);

    // pokus podla id alebo null.
    Attempt getById(long id);

    // pokusy pouzivatela, najnovsie prve.
    List<Attempt> getByUserId(long userId);
}
