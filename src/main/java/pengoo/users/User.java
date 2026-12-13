package pengoo.users;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.ToString;

import java.time.LocalDateTime;

// Entita User pouzivatelsky ucet (tabulka users).
// Lombok (https://projectlombok.org) vygeneruje gettery, settery a konstruktory.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    private String username;
    private String email;
    @JsonIgnore
    @ToString.Exclude
    private String passwordHash;     // heslo ulozene ako BCrypt hash, nikdy nie ako obycajny text
    private Long preferredLanguageId;   // id z tabulky language
    private boolean admin;
    private LocalDateTime createdAt;
}