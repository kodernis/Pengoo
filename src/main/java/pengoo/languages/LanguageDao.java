package pengoo.languages;

import java.util.List;

// dao pre jazyky.
// jazyky sa iba citaju (su v init.sql).
public interface LanguageDao {

    List<Language> getAll();

    // jazyk alebo null.
    Language getById(long id);

    // jazyk alebo null.
    Language getByCode(String code);
}