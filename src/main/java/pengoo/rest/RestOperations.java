package pengoo.rest;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;


// vytvara a odosiela HTTP poziadavky na REST server
// a spracovava odpovede zo servera.

public class RestOperations {

    private final ObjectMapper json; //objekt to json
    private final URI baseURI;
    private final HttpClient httpClient; //odosielanie HTTP poziadaviek


    //autorizacna hlavicka pre HTTP Basic.
    private String authHeader;

    public RestOperations(ObjectMapper json, URI baseURI, HttpClient httpClient){
        this.json = json;
        this.baseURI = baseURI;
        this.httpClient = httpClient;
    }

    //? wildcard - lubovolny typ, ked ne potrebujeme konkrenty typ a nebudeme z nim pracovat
    //T - genericky typ, s ktorym dalej pracujeme
    public void checkStatus(RestResponse<?> response, int expectedStatus){
        if(response.statusCode() != expectedStatus){
            throw new RestClientException("HTTP error: " + response.statusCode() + " - " + response.errorMessage());
        }
    }

    //vytvorenie HTTP poziadavky s autorizaciou.
    private HttpRequest.Builder requestBuilder(String path) {
        var builder = HttpRequest.newBuilder(baseURI.resolve(path));

        if (authHeader != null) {
            builder.header("Authorization", authHeader);
        }

        return builder;
    }


    //prihlasenie pouzivatela cez HTTP Basic.
    public <T> RestResponse<T> login(String email, String password, Class<T> type) {
        String oldAuthHeader = authHeader;
        String credentials = email.trim().toLowerCase(Locale.ROOT) + ":" + password;

        authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        boolean success = false;

        try {
            var response = POSTRequest("/auth/login", null, type);

            success = response.statusCode() == 200;

            return response;
        } finally {
            if (!success) {
                authHeader = oldAuthHeader;
            }
        }
    }

    //odhlasenie pouzivatela.
    public void logout() {
        authHeader = null;
    }

    //prevod objektu na JSON
    private HttpRequest.BodyPublisher createBody(Object body) {
        try {
            if (body == null) {
                return HttpRequest.BodyPublishers.noBody();
            }
            return HttpRequest.BodyPublishers.ofString(
                    json.writeValueAsString(body)
            );
        } catch (IOException e) {
            throw new RestClientException("JSON conversion failed", e);
        }
    }

    //odoslanie poziadavky a spracovanie odpovede
    private <T> RestResponse<T> executeRequest(HttpRequest request, JavaType type) {
        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            int statusCode = response.statusCode();

            if (statusCode >= 500) {
                throw new RestClientException(
                        "Server error: " + statusCode
                );
            }

            T result = null;
            String errorMessage = null;

            if (statusCode >= 200 && statusCode < 300) {
                if (!response.body().isBlank()
                        && !type.hasRawClass(Void.class)) {

                    result = json.readValue(response.body(), type);
                }
            } else {
                errorMessage = getErrorMessage(response);
            }
            return new RestResponse<>(
                    statusCode, result, errorMessage
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RestClientException("REST request interrupted", e);

        } catch (IOException e) {
            throw new RestClientException("REST request failed", e);
        }
    }

    //ziskanie jedneho objektu
    public <T> RestResponse<T> GETRequest(String path, Class<T> type){
        HttpRequest request = requestBuilder(path).GET().build();

        return executeRequest(request, json.constructType(type));
    }

    //zikanie zoznamu objektov
    public <T> RestResponse<List<T>> GETListRequest(String path, Class<T> type){
        HttpRequest request = requestBuilder(path).GET().build();

        JavaType listType = json.getTypeFactory().constructCollectionType(List.class, type);

        return executeRequest(request, listType);
    }


    //vytvaranie noveho zaznamu
    public <T> RestResponse<T> POSTRequest(String path, Object body, Class<T> type){
        HttpRequest request = requestBuilder(path).header("Content-Type", "application/json")
                .POST(createBody(body)).build();

        return executeRequest(request, json.constructType(type));
    }

    // uprava existujuceho zaznamu
    public <T> RestResponse<T> PUTRequest(
            String path, Object body, Class<T> type) {

        HttpRequest request = requestBuilder(path)
                .header("Content-Type", "application/json")
                .PUT(createBody(body))
                .build();

        return executeRequest(request, json.constructType(type));
    }

    // odstranenie zaznamu
    public RestResponse<Void> DELETERequest(String path) {
        HttpRequest request = requestBuilder(path)
                .DELETE()
                .build();

        return executeRequest(request, json.constructType(Void.class));
    }



    // spracovanie chybovej spravy zo servera
    private String getErrorMessage(HttpResponse<String> response) {
        try {
            JsonNode error = json.readTree(response.body());

            if (error != null) {
                return error.path("errorMessage").asText(
                        error.path("message").asText(
                                "HTTP error: " + response.statusCode()
                        )
                );
            }
        } catch (IOException e) {
            return "HTTP error: " + response.statusCode();
        }
        return "HTTP error: " + response.statusCode();
    }


    //aktualizacia autorizacnych udajov po zmene e-mailu alebo hesla.
    public void updateCredentials(String email, String newPassword) {
        if (newPassword == null || newPassword.isEmpty()) {
            String credentials = new String(
                    Base64.getDecoder().decode(authHeader.substring(6)),
                    StandardCharsets.UTF_8
            );

            newPassword = credentials.substring(
                    credentials.indexOf(':') + 1);
        }

        String credentials = email + ":" + newPassword;

        authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }




}
