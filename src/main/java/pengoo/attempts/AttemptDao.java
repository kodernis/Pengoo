package pengoo.attempts;

import java.util.List;

// DAO rozhranie pre pokusy o test.
public interface AttemptDao {

    // ulozi novy pokus a vrati ho aj s novym id
    Attempt save(Attempt attempt);

    // ulozi koniec testu: cas dokoncenia, skore a pocet otazok
    void update(Attempt attempt);

    // vrati pokus alebo null, ak taky neexistuje
    Attempt getById(long id);

    // vsetky pokusy pouzivatela, najnovsie ako prve
    List<Attempt> getByUserId(long userId);
}
