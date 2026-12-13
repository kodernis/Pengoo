package pengoo.languages;

import pengoo.rest.RestOperations;

import java.util.List;

public class RestLanguageDao implements LanguageDao{

    private final RestOperations restOperations;

    public RestLanguageDao(RestOperations restOperations){
        this.restOperations = restOperations;
    }


    //zikanie vsetkych jazykov
    @Override
    public List<Language> getAll() {
        var response = restOperations.GETListRequest("/languages/get-all", Language.class);

        restOperations.checkStatus(response,200);

        return response.body();
    }

    //ziskanie jazuka podla ID
    @Override
    public Language getById(long id) {
        var response = restOperations.GETRequest("/languages/get-by-id/" + id, Language.class);

        if(response.statusCode() == 404){
            return null;
        }

        restOperations.checkStatus(response,200);
        return response.body();
    }

    //zikanie jazyka podla kodu
    @Override
    public Language getByCode(String code) {
        var response = restOperations.GETRequest("/languages/get-by-code/" + code, Language.class);

        if(response.statusCode() == 404){
            return null;
        }
        restOperations.checkStatus(response, 200);

        return response.body();
    }
}
