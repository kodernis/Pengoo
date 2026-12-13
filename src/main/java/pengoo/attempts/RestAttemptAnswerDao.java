package pengoo.attempts;

import pengoo.rest.RestOperations;

import java.util.List;

public class RestAttemptAnswerDao implements AttemptAnswerDao {

    private final RestOperations restOperations;

    public RestAttemptAnswerDao(RestOperations restOperations) {
        this.restOperations = restOperations;
    }

    //ulozenie novej odpovede.
    @Override
    public AttemptAnswer save(AttemptAnswer answer) {
        var response = restOperations.POSTRequest(
                "/attempt-answers/save", answer, AttemptAnswer.class);

        restOperations.checkStatus(response, 201);
        answer.setId(response.body().getId());

        return answer;
    }

    //ziskanie vsetkych odpovedi podla ID pokusu.
    @Override
    public List<AttemptAnswer> getByAttemptId(long attemptId) {
        var response = restOperations.GETListRequest(
                "/attempt-answers/get-by-attempt-id/" + attemptId,
                AttemptAnswer.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }
}