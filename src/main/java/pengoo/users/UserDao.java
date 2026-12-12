package pengoo.users;

import java.util.List;

// DAO rozhranie pre pouzivatelov.
public interface UserDao {

    // ulozi noveho pouzivatela a vrati ho aj s novym id
    User save(User user);

    // zmeni meno, e-mail, heslo a jazyk existujuceho pouzivatela
    void update(User user);

    // vrati pouzivatela alebo null, ak taky neexistuje
    User getById(long id);

    // vrati pouzivatela alebo null, ak taky neexistuje
    User getByEmail(String email);

    // vsetci pouzivatelia (admin panel)
    List<User> getAll();

    // vymaze pouzivatela; jeho testy a progres vymaze databaza (ON DELETE CASCADE)
    void delete(long id);
}
