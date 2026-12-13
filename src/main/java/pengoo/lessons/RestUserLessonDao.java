package pengoo.lessons;

import pengoo.rest.RestOperations;

public class RestUserLessonDao implements UserLessonDao {

    private final RestOperations restOperations;

    public RestUserLessonDao(RestOperations restOperations) {
        this.restOperations = restOperations;
    }

    //kontrola, ci pouzivatel dokoncil lekciu.
    @Override
    public boolean isStudied(long userId, long lessonId) {
        var response = restOperations.GETRequest(
                "/user-lessons/is-studied/" + userId + "/" + lessonId,
                Boolean.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //oznacenie lekcie ako dokoncenej.
    @Override
    public void markStudied(long userId, long lessonId) {
        var response = restOperations.POSTRequest(
                "/user-lessons/mark-studied/" + userId + "/" + lessonId,
                null, Void.class);

        restOperations.checkStatus(response, 204);
    }
}