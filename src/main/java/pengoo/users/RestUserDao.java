package pengoo.users;

import pengoo.rest.RestOperations;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class RestUserDao implements UserDao {

    private final RestOperations restOperations;

    public RestUserDao(RestOperations restOperations) {
        this.restOperations = restOperations;
    }

    //prihlasenie pouzivatela.
    public User login(String email, String password) {
        var response = restOperations.login(
                email, password, User.class);

        if (response.statusCode() == 401) {
            throw new IllegalArgumentException("validation.login");
        }

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //registracia noveho pouzivatela.
    public User register(UserRequest request) {
        var response = restOperations.POSTRequest("/auth/register", request, User.class);

        if (response.statusCode() == 400) {
            throw new IllegalArgumentException(response.errorMessage());
        }

        restOperations.checkStatus(response, 201);
        return response.body();
    }

    //vytvorenie pouzivatela administratorom.
    public User save(UserRequest request) {
        var response = restOperations.POSTRequest("/users/save", request, User.class);

        if (response.statusCode() == 400) {
            throw new IllegalArgumentException(response.errorMessage());
        }

        restOperations.checkStatus(response, 201);
        return response.body();
    }

    //uprava pouzivatela administratorom.
    public void update(long id, UserRequest request) {
        var response = restOperations.PUTRequest("/users/update/" + id, request, Void.class);

        if (response.statusCode() == 400) {
            throw new IllegalArgumentException(response.errorMessage());
        }

        restOperations.checkStatus(response, 204);
    }

    //ziskanie pouzivatela podla ID.
    @Override
    public User getById(long id) {
        var response = restOperations.GETRequest("/users/get-by-id/" + id, User.class);

        if (response.statusCode() == 404) {
            return null;
        }

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie pouzivatela podla e-mailu.
    @Override
    public User getByEmail(String email) {
        String encodedEmail = URLEncoder.encode(
                email, StandardCharsets.UTF_8);

        var response = restOperations.GETRequest("/users/get-by-email?email=" + encodedEmail,
                User.class);

        if (response.statusCode() == 404) {
            return null;
        }

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie vsetkych pouzivatelov.
    @Override
    public List<User> getAll() {
        var response = restOperations.GETListRequest("/users/get-all", User.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //odstranenie pouzivatela.
    @Override
    public void delete(long id) {
        var response = restOperations.DELETERequest("/users/delete/" + id);

        if (response.statusCode() == 400) {
            throw new IllegalArgumentException(response.errorMessage());
        }

        restOperations.checkStatus(response, 204);
    }

    //REST pouziva UserRequest namiesto objektu s hashom hesla.
    @Override
    public User save(User user) {
        throw new UnsupportedOperationException("Use UserRequest");
    }

    @Override
    public void update(User user) {
        throw new UnsupportedOperationException("Use UserRequest");
    }

    //aktualizacia prihlasovacich udajov klienta.
    public void updateCredentials(String email, String password) {
        restOperations.updateCredentials(email, password);
    }

    //odoslanie poziadavky na upravu profilu.
    private User updateProfile(String path, Object body) {
        var response = restOperations.PUTRequest(path, body, User.class);

        if (response.statusCode() == 400) {
            throw new IllegalArgumentException(response.errorMessage());
        }

        restOperations.checkStatus(response, 200);

        return response.body();
    }

    //zmena pouzivatelskeho mena.
    public User changeUsername(String username) {
        return updateProfile("/profile/username",
                new ProfileRequest(username));
    }

    //zmena e-mailu.
    public User changeEmail(String email) {
        return updateProfile("/profile/email",
                new ProfileRequest(email));
    }

    //zmena hesla.
    public User changePassword(String password) {
        return updateProfile("/profile/password",
                new ProfileRequest(password));
    }

    //zmena preferovaneho jazyka.
    public User changeLanguage(long languageId) {
        return updateProfile("/profile/language/" + languageId, null);
    }
    //odhlasenie pouzivatela.
    public void logout() {
        restOperations.logout();
    }
}