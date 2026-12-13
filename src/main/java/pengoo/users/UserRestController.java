package pengoo.users;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pengoo.Factory;
import pengoo.languages.Language;

import java.security.Principal;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
public class UserRestController {

    private final UserDao dao = Factory.INSTANCE.getUserDao();
    private final UserService service = Factory.INSTANCE.getUserService();

    //registracia noveho pouzivatela.
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public User register(@RequestBody UserRequest request) {
        validateRequest(request);

        return service.register(
                request.username(),
                request.email(),
                request.password(),
                request.repeatPassword(),
                getLanguage(request.preferredLanguageId())
        );
    }

    //ziskanie vsetkych pouzivatelov pre admina.
    @GetMapping("/users/get-all")
    public List<User> getAll() {
        return service.getAllUsers();
    }

    //ziskanie pouzivatela podla ID.
    @GetMapping("/users/get-by-id/{id}")
    public User getById(@PathVariable long id, Principal principal) {
        User current = getCurrentUser(principal);

        if (!current.isAdmin() && current.getId() != id) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return findUser(id);
    }

    //ziskanie pouzivatela podla e-mailu.
    @GetMapping("/users/get-by-email")
    public User getByEmail(@RequestParam String email, Principal principal) {
        User current = getCurrentUser(principal);
        email = email.trim().toLowerCase(Locale.ROOT);

        if (!current.isAdmin() && !current.getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        User user = dao.getByEmail(email);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return user;
    }

    //vytvorenie pouzivatela administratorom.
    @PostMapping("/users/save")
    @ResponseStatus(HttpStatus.CREATED)
    public User save(@RequestBody UserRequest request) {
        validateRequest(request);

        return service.createUser(
                request.username(),
                request.email(),
                request.password(),
                getLanguage(request.preferredLanguageId()),
                request.admin()
        );
    }

    //uprava pouzivatela administratorom.
    @PutMapping("/users/update/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable long id,
                       @RequestBody UserRequest request,
                       Principal principal) {

        validateRequest(request);

        service.updateUser(
                findUser(id),
                request.username(),
                request.email(),
                request.password(),
                getLanguage(request.preferredLanguageId()),
                request.admin(),
                getCurrentUser(principal)
        );
    }

    //odstranenie pouzivatela administratorom.
    @DeleteMapping("/users/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id, Principal principal) {
        service.deleteUser(findUser(id), getCurrentUser(principal));
    }

    //ziskanie aktualne prihlaseneho pouzivatela.
    private User getCurrentUser(Principal principal) {
        User user = dao.getByEmail(principal.getName());

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return user;
    }

    //vyhladanie pouzivatela v databaze.
    private User findUser(long id) {
        User user = dao.getById(id);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return user;
    }

    //ziskanie jazyka podla ID.
    private Language getLanguage(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("validation.language");
        }

        Language language = Factory.INSTANCE.getLanguageDao().getById(id);

        if (language == null) {
            throw new IllegalArgumentException("validation.language");
        }

        return language;
    }

    //kontrola povinnych udajov.
    private void validateRequest(UserRequest request) {
        if (request.username() == null ||
                request.email() == null ||
                request.password() == null) {

            throw new IllegalArgumentException("validation.required");
        }
    }

    //spracovanie chyb biznis logiky.
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidation(IllegalArgumentException e) {
        return Map.of("errorMessage", e.getMessage());
    }

    //zmena vlastneho pouzivatelskeho mena.
    @PutMapping("/profile/username")
    public User changeUsername(@RequestBody ProfileRequest request, Principal principal) {

        User user = getCurrentUser(principal);
        service.changeUsername(user, requireValue(request));

        return user;
    }

    //zmena vlastneho e-mailu.
    @PutMapping("/profile/email")
    public User changeEmail(@RequestBody ProfileRequest request, Principal principal) {

        User user = getCurrentUser(principal);
        service.changeEmail(user, requireValue(request));

        return user;
    }

    //zmena vlastneho hesla.
    @PutMapping("/profile/password")
    public User changePassword(@RequestBody ProfileRequest request, Principal principal) {

        User user = getCurrentUser(principal);
        service.changePassword(user, requireValue(request));

        return user;
    }

    //zmena preferovaneho jazyka.
    @PutMapping("/profile/language/{id}")
    public User changeLanguage(@PathVariable long id, Principal principal) {

        User user = getCurrentUser(principal);
        service.changeLanguage(user, getLanguage(id));

        return user;
    }

    //kontrola prijatej hodnoty.
    private String requireValue(ProfileRequest request) {
        if (request.value() == null) {
            throw new IllegalArgumentException("validation.required");
        }

        return request.value();
    }
}