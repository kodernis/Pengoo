package pengoo.rest;

// robime vlastne vynimki pre chyby pri komunikacii s REST
public class RestClientException extends RuntimeException {

    //vynimka s chybovou spravou
    public RestClientException(String message){
        super(message);
    }

    //vynimka s chybovou spravou a povodnou pricinou chyby
    public RestClientException(String message, Throwable cause){
        super(message, cause);
    }
}
