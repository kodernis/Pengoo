package pengoo.lessons;

import pengoo.rest.RestOperations;

import java.util.List;

public class RestLessonDao implements LessonDao {

    private final RestOperations restOperations;

    public RestLessonDao(RestOperations restOperations) {
        this.restOperations = restOperations;
    }

    //ziskanie vsetkych lekcii.
    @Override
    public List<Lesson> getAll() {
        var response = restOperations.GETListRequest("/lessons/get-all", Lesson.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie lekcie podla ID.
    @Override
    public Lesson getById(long id) {
        var response = restOperations.GETRequest("/lessons/get-by-id/" + id, Lesson.class);

        if (response.statusCode() == 404) {
            return null;
        }

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ziskanie lekcii podla ID temy.
    @Override
    public List<Lesson> getByTopicId(long topicId) {
        var response = restOperations.GETListRequest("/lessons/get-by-topic-id/" + topicId, Lesson.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //ulozenie novej lekcie.
    @Override
    public Lesson save(Lesson lesson) {
        var response = restOperations.POSTRequest("/lessons/save", lesson, Lesson.class);

        restOperations.checkStatus(response, 201);
        lesson.setId(response.body().getId());

        return lesson;
    }

    //uprava existujucej lekcie.
    @Override
    public void update(Lesson lesson) {
        var response = restOperations.PUTRequest("/lessons/update", lesson, Void.class);

        restOperations.checkStatus(response, 204);
    }

    //odstranenie lekcie podla ID.
    @Override
    public void delete(long id) {
        var response = restOperations.DELETERequest("/lessons/delete/" + id);

        restOperations.checkStatus(response, 204);
    }
}