package pengoo.attempts;

import pengoo.rest.RestOperations;

import java.util.List;

public class RestAttemptQuestionDao implements AttemptQuestionDao {

    private final RestOperations restOperations;

    public RestAttemptQuestionDao(RestOperations restOperations) {
        this.restOperations = restOperations;
    }

    //ulozenie novej otazky.
    @Override
    public AttemptQuestion save(AttemptQuestion question) {
        var response = restOperations.POSTRequest(
                "/attempt-questions/save", question, AttemptQuestion.class);

        restOperations.checkStatus(response, 201);
        question.setId(response.body().getId());

        return question;
    }

    //ziskanie vsetkych otazok podla ID pokusu.
    @Override
    public List<AttemptQuestion> getByAttemptId(long attemptId) {
        var response = restOperations.GETListRequest(
                "/attempt-questions/get-by-attempt-id/" + attemptId,
                AttemptQuestion.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }
}