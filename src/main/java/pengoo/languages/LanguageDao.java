package pengoo.languages;

import java.util.List;

// DAO rozhranie pre jazyky - hovori CO vieme robit, nie AKO.
// Jazyky sa iba citaju (vklada ich init.sql), preto tu nie je save ani delete.
public interface LanguageDao {

    List<Language> getAll();

    // vrati jazyk alebo null, ak taky neexistuje
    Language getById(long id);

    // vrati jazyk alebo null, ak taky neexistuje
    Language getByCode(String code);
}