package pengoo.rest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

// chyby z db pre vsetky rest controllery.
// duplicita alebo zaznam ktory sa pouziva -> 409 namiesto 500,
// Rest*Dao z toho spravi vynimku pre ContentService.
// DuplicateKeyException je podtrieda, staci jedna metoda.
@RestControllerAdvice
public class RestErrorHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleConflict(DataIntegrityViolationException e) {
        return Map.of("errorMessage", "conflict");
    }
}
