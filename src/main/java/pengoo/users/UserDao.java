package pengoo.users;

import java.util.List;

// dao pre pouzivatelov.
public interface UserDao {

    // ulozenie pouzivatela, vrati aj id.
    User save(User user);

    // uprava pouzivatela.
    void update(User user);

    // pouzivatel alebo null.
    User getById(long id);

    // pouzivatel alebo null.
    User getByEmail(String email);

    // vsetci pouzivatelia pre admina.
    List<User> getAll();

    // mazanie pouzivatela, testy zmaze db (CASCADE).
    void delete(long id);
}
