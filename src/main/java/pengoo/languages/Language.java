package pengoo.languages;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Entita Language - podporovany jazyk (tabulka language).
// Lombok (https://projectlombok.org) vygeneruje gettery, settery, equals, hashCode, toString a konstruktory.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Language {

    private Long id;
    private String code;   // napr. "sk", "uk"
    private String name;   // napr. "Slovenčina"
}