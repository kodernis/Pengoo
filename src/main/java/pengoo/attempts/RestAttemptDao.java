package pengoo.attempts;

import pengoo.rest.RestOperations;

import java.util.List;

public class RestAttemptDao implements AttemptDao {

    private final RestOperations restOperations;

    public RestAttemptDao(RestOperations restOperations) {
        this.restOperations = restOperations;
    }

    //ulozenie noveho pokusu.
    @Override
    public Attempt save(Attempt attempt) {
        var response = restOperations.POSTRequest("/attempts/save", attempt, Attempt.class);

        restOperations.checkStatus(response, 201);
        attempt.setId(response.body().getId());

        return attempt;
    }

    //aktualizacia vysledkov pokusu.
    @Override
    public void update(Attempt attempt) {
        var response = restOperations.PUTRequest("/attempts/update", attempt, Void.class);

        restOperations.checkStatus(response, 204);
    }

    //ziskanie pokusu podla ID.
    @Override
    public Attempt getById(long id) {
        var response = restOperations.GETRequest("/attempts/get-by-id/" + id, Attempt.class);

        if (response.statusCode() == 404) {
            return null;
        }

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie vsetkych pokusov pouzivatela.
    @Override
    public List<Attempt> getByUserId(long userId) {
        var response = restOperations.GETListRequest(
                "/attempts/get-by-user-id/" + userId, Attempt.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }
}