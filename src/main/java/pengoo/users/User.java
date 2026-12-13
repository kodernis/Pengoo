package pengoo.users;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.ToString;

import java.time.LocalDateTime;

// pouzivatel (tabulka users).
// Lombok (https://projectlombok.org) - gettery, settery, konstruktory.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    private String username;
    private String email;
    @JsonIgnore
    @ToString.Exclude
    private String passwordHash;     // BCrypt hash, nie heslo
    private Long preferredLanguageId;   // id jazyka
    private boolean admin;
    private LocalDateTime createdAt;
}