package pengoo.rest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

// Spolocne spracovanie chyb pre vsetky REST controllery na serveri.
// Ked databaza odmietne zmenu (duplicitny zaznam alebo zaznam, ktory sa este pouziva),
// server vrati 409 Conflict namiesto 500. Rest*Dao na klientovi z 409 opat vytvori
// DuplicateKeyException alebo DataIntegrityViolationException, ktore ocakava ContentService.
// DuplicateKeyException je podtrieda DataIntegrityViolationException, preto staci jedna metoda.
@RestControllerAdvice
public class RestErrorHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleConflict(DataIntegrityViolationException e) {
        return Map.of("errorMessage", "conflict");
    }
}
