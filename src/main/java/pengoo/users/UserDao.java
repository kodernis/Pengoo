package pengoo.users;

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
}