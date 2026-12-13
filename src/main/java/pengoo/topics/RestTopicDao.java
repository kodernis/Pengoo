package pengoo.topics;

import pengoo.rest.RestOperations;
import pengoo.rest.RestResponse;
import pengoo.rest.RestClientException;

import java.util.List;

//var - kompilator automaticky podla hodnoty aky piseme alebo aky vari func
public class RestTopicDao implements TopicDao{

    private final RestOperations restOperations;

    public RestTopicDao(RestOperations restOperations){
        this.restOperations = restOperations;
    }

    //vsetky temy
    @Override
    public List<Topic> getAll() {
        var response = restOperations.GETListRequest("/topics/get-all", Topic.class);

        restOperations.checkStatus(response, 200);
        return response.body();
    }

    //temy podla ID
    @Override
    public Topic getById(long id) {
        var response = restOperations.GETRequest("/topics/get-by-id/" + id, Topic.class);

        if(response.statusCode() == 404){
            return null;
        }
        restOperations.checkStatus(response, 200);

        return response.body();
    }

    //ulozenie novej temy
    @Override
    public Topic save(Topic topic) {
        var response = restOperations.POSTRequest("/topics/save", topic, Topic.class);
        restOperations.checkStatus(response, 201);
        topic.setId(response.body().getId());

        return topic;
    }

    //uprava existujucej temy
    @Override
    public void update(Topic topic) {
        var response = restOperations.PUTRequest("topics/update", topic, Void.class);
        restOperations.checkStatus(response, 204);
    }

    @Override
    public void delete(long id) {
        var response = restOperations.DELETERequest("/topics/delete/" + id);
        restOperations.checkStatus(response,204);
    }
}
